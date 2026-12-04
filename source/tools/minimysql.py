#!/usr/bin/env python3
"""
minimysql: may chu noi chuyen bang giao thuc MySQL, luu du lieu bang SQLite.
Du de chay game server Long Tinh (Connector/J 5.1) khi khong co MySQL that.

  python3 minimysql.py --data DIR --port 3306 [--import db:file.sql ...]
"""
import argparse, os, re, socket, socketserver, sqlite3, struct, threading, time, datetime, hashlib, sys, traceback

LOCK = threading.RLock()
DATA_DIR = '.'
DB_FILES = {}
MYSQL8 = False
PASSWORD = None
_RSA = None           # ten db -> duong dan file
VERBOSE = False
QUERY_LOG = None

# ---------------------------------------------------------------- SQL dich

def mysql_tokens(sql):
    """Tach SQL thanh cac phan: ('s', chuoi da giai ma) | ('i', dinh danh) | ('b', bytes) | ('c', code)."""
    out = []; i = 0; n = len(sql); buf = []
    def flush():
        if buf: out.append(('c', ''.join(buf))); buf.clear()
    while i < n:
        ch = sql[i]
        if ch == '_' and sql[i:i+8].lower() == '_binary\'':
            flush(); i += 7; s, i = read_str(sql, i, "'"); out.append(('b', s.encode('latin-1', 'replace')))
            continue
        if ch == "'" or ch == '"':
            flush(); s, i = read_str(sql, i, ch); out.append(('s', s)); continue
        if ch == '`':
            flush(); j = sql.index('`', i + 1); out.append(('i', sql[i+1:j])); i = j + 1; continue
        if ch == '-' and sql[i:i+2] == '--':
            j = sql.find('\n', i); i = n if j < 0 else j; continue
        if ch == '#':
            j = sql.find('\n', i); i = n if j < 0 else j; continue
        if ch == '/' and sql[i:i+2] == '/*':
            j = sql.find('*/', i + 2); i = n if j < 0 else j + 2; buf.append(' '); continue
        buf.append(ch); i += 1
    flush()
    return out

ESC = {'0': '\0', "'": "'", '"': '"', 'b': '\b', 'n': '\n', 'r': '\r', 't': '\t', 'Z': '\x1a', '\\': '\\', '%': '\\%', '_': '\\_'}

def read_str(sql, i, q):
    i += 1; out = []
    while i < len(sql):
        c = sql[i]
        if c == '\\' and i + 1 < len(sql):
            out.append(ESC.get(sql[i+1], sql[i+1])); i += 2; continue
        if c == q:
            if i + 1 < len(sql) and sql[i+1] == q: out.append(q); i += 2; continue
            return ''.join(out), i + 1
        out.append(c); i += 1
    return ''.join(out), i

def emit(tokens):
    parts = []
    for t, v in tokens:
        if t == 'c': parts.append(v)
        elif t == 'i': parts.append('"%s"' % v)
        elif t == 's': parts.append("'" + v.replace("'", "''") + "'")
        elif t == 'b': parts.append("X'" + v.hex() + "'")
    return ''.join(parts)

def map_code(tokens, fn):
    return [(t, fn(v)) if t == 'c' else (t, v) for t, v in tokens]

def translate_dml(sql):
    toks = mysql_tokens(sql)
    head = ''.join(v for t, v in toks if t == 'c').strip().lower()
    first = head.split(None, 1)[0] if head else ''
    def fix(c):
        c = re.sub(r'(?i)\binsert\s+ignore\b', 'INSERT OR IGNORE', c)
        c = re.sub(r'(?i)\bcurdate\(\)\s*\+\s*interval\s+(\d+)\s+day', r"date('now','localtime','+\1 day')", c)
        c = re.sub(r'(?i)\bcurdate\(\)\s*-\s*interval\s+(\d+)\s+day', r"date('now','localtime','-\1 day')", c)
        c = re.sub(r'(?i)\bnow\(\)\s*-\s*interval\s+(\d+)\s+(day|hour|minute|second)', r"datetime('now','localtime','-\1 \2')", c)
        c = re.sub(r'(?i)\bnow\(\)\s*\+\s*interval\s+(\d+)\s+(day|hour|minute|second)', r"datetime('now','localtime','+\1 \2')", c)
        c = re.sub(r'(?i)\bfor\s+update\b', '', c)
        c = re.sub(r'(?i)\blast_insert_id\(\)', 'last_insert_rowid()', c)
        c = re.sub(r'(?i)\brand\(\)', 'random()', c)
        c = re.sub(r'(?i)\bvalues\s*\(\s*"?(\w+)"?\s*\)(?=\s*(,|$))', r'excluded.\1', c) if 'duplicate' in head else c
        c = re.sub(r'(?i)\bon\s+duplicate\s+key\s+update\b', 'ON CONFLICT DO UPDATE SET', c)
        return c
    toks = map_code(toks, fix)
    if first in ('update', 'delete'):
        # bo bi danh bang: UPDATE pet t SET t.x=... / DELETE FROM pet t WHERE t.x=...
        c0 = toks[0][1] if toks and toks[0][0] == 'c' else ''
        m = re.match(r'(?is)\s*(update|delete\s+from)\s+("?\w+"?)\s+(?!set\b|where\b)(\w+)\s+(set|where)\b', c0)
        if m:
            alias = m.group(3)
            toks[0] = ('c', c0[:m.start(3)] + c0[m.end(3):])
            toks = map_code(toks, lambda c: re.sub(r'\b%s\.' % re.escape(alias), '', c))
        # bo "LIMIT n" o cuoi (SQLite khong ho tro)
        for k in range(len(toks) - 1, -1, -1):
            t, v = toks[k]
            if t == 'c':
                nv = re.sub(r'(?i)\blimit\s+\d+\s*;?\s*$', '', v)
                toks[k] = (t, nv); break
    if first == 'truncate':
        m = re.match(r'(?is)\s*truncate\s+(table\s+)?', toks[0][1])
        toks[0] = ('c', 'DELETE FROM ' + toks[0][1][m.end():])
    return emit(toks)

TYPE_INT = re.compile(r'(?i)^(tinyint|smallint|mediumint|int|integer|bigint|bit|bool|boolean|year)\b')
TYPE_REAL = re.compile(r'(?i)^(float|double|decimal|numeric|real)\b')
TYPE_BLOB = re.compile(r'(?i)^(blob|tinyblob|mediumblob|longblob|binary|varbinary)\b')
TYPE_DATE = re.compile(r'(?i)^(timestamp|datetime|date|time)\b')

def split_top(body):
    parts, depth, cur, i = [], 0, [], 0
    s = body
    q = None
    for ch in s:
        if q:
            cur.append(ch)
            if ch == q: q = None
            continue
        if ch in "'\"": q = ch; cur.append(ch); continue
        if ch == '(': depth += 1
        if ch == ')': depth -= 1
        if ch == ',' and depth == 0: parts.append(''.join(cur).strip()); cur = []; continue
        cur.append(ch)
    if ''.join(cur).strip(): parts.append(''.join(cur).strip())
    return parts

def translate_create(sql):
    s = emit(mysql_tokens(sql)).strip().rstrip(';')
    m = re.match(r'(?is)create\s+table\s+(if\s+not\s+exists\s+)?("?[\w.]+"?)\s*\((.*)\)\s*([^)]*)$', s)
    if not m: raise ValueError('khong hieu CREATE TABLE: ' + s[:120])
    ine, name, body = m.group(1), m.group(2).strip('"'), m.group(3)
    if '.' in name: name = name.split('.')[-1]
    cols, pk, uniq, idx, auto = [], None, [], [], None
    for p in split_top(body):
        pl = p.lower()
        if pl.startswith('primary key'):
            pk = re.findall(r'"?(\w+)"?', p[p.index('(')+1:p.rindex(')')]); continue
        if pl.startswith('unique'):
            uniq.append(p[p.index('('):p.rindex(')')+1]); continue
        if pl.startswith(('key ', 'index ', 'fulltext', 'constraint', 'foreign')):
            if pl.startswith(('key ', 'index ')):
                idx.append(p[p.index('('):p.rindex(')')+1])
            continue
        cm = re.match(r'(?is)"?(\w+)"?\s+(\w+)(\([^)]*\))?(.*)$', p)
        cname, ctype, rest = cm.group(1), cm.group(2), cm.group(4)
        if TYPE_INT.match(ctype): st = 'INTEGER'
        elif TYPE_REAL.match(ctype): st = 'REAL'
        elif TYPE_BLOB.match(ctype): st = 'BLOB'
        elif TYPE_DATE.match(ctype): st = 'TEXT'
        else: st = 'TEXT COLLATE NOCASE'
        rl = rest.lower()
        d = ''
        dm = re.search(r"(?is)\bdefault\s+('(?:[^']|'')*'|-?[\d.]+|null|current_timestamp(\(\d*\))?|b'\d+')", rest)
        if dm:
            v = dm.group(1)
            if v.lower().startswith('current_timestamp'): d = " DEFAULT (datetime('now','localtime'))"
            elif v.lower().startswith("b'"): d = ' DEFAULT %d' % int(v[2:-1], 2)
            else: d = ' DEFAULT ' + v
        nn = ' NOT NULL' if 'not null' in rl and 'auto_increment' not in rl else ''
        if 'auto_increment' in rl:
            auto = cname
            cols.append('"%s" INTEGER PRIMARY KEY AUTOINCREMENT' % cname); continue
        cols.append('"%s" %s%s%s' % (cname, st, nn, d))
    if pk and not auto:
        cols.append('PRIMARY KEY (%s)' % ','.join('"%s"' % c for c in pk))
    for u in uniq: cols.append('UNIQUE ' + u)
    ddl = 'CREATE TABLE %s"%s" (\n  %s\n)' % ('IF NOT EXISTS ' if ine else '', name, ',\n  '.join(cols))
    extra = ['CREATE INDEX IF NOT EXISTS "idx_%s_%d" ON "%s" %s' % (name, k, name, cols_) for k, cols_ in enumerate(idx)]
    return [ddl] + extra

# ---------------------------------------------------------------- ham MySQL cho SQLite

def _now(): return datetime.datetime.now().strftime('%Y-%m-%d %H:%M:%S')
FMT = {'%Y': '%Y', '%m': '%m', '%d': '%d', '%H': '%H', '%i': '%M', '%s': '%S', '%S': '%S', '%y': '%y', '%e': '%d', '%c': '%m', '%k': '%H'}

def _parse_dt(v):
    if v is None: return None
    if isinstance(v, (int, float)): return datetime.datetime.fromtimestamp(v)
    s = str(v)
    for f in ('%Y-%m-%d %H:%M:%S.%f', '%Y-%m-%d %H:%M:%S', '%Y-%m-%d'):
        try: return datetime.datetime.strptime(s[:26], f)
        except ValueError: pass
    return None

def date_format(v, f):
    d = _parse_dt(v)
    if d is None: return None
    return d.strftime(re.sub(r'%[a-zA-Z]', lambda m: FMT.get(m.group(0), m.group(0)), f))

def register(conn):
    conn.create_function('NOW', 0, _now)
    conn.create_function('SYSDATE', 0, _now)
    conn.create_function('CURDATE', 0, lambda: datetime.date.today().isoformat())
    conn.create_function('UNIX_TIMESTAMP', 0, lambda: int(time.time()))
    conn.create_function('UNIX_TIMESTAMP', 1, lambda v: int(_parse_dt(v).timestamp()) if _parse_dt(v) else None)
    conn.create_function('FROM_UNIXTIME', 1, lambda v: datetime.datetime.fromtimestamp(int(v)).strftime('%Y-%m-%d %H:%M:%S'))
    conn.create_function('DATE_FORMAT', 2, date_format)
    conn.create_function('TO_DAYS', 1, lambda v: _parse_dt(v).toordinal() + 365 if _parse_dt(v) else None)
    conn.create_function('DATEDIFF', 2, lambda a, b: (_parse_dt(a).date() - _parse_dt(b).date()).days if _parse_dt(a) and _parse_dt(b) else None)
    conn.create_function('CONCAT', -1, lambda *a: None if any(x is None for x in a) else ''.join(str(x) for x in a))
    conn.create_function('GREATEST', -1, lambda *a: max(a))
    conn.create_function('LEAST', -1, lambda *a: min(a))
    conn.create_function('MD5', 1, lambda v: hashlib.md5(str(v).encode()).hexdigest() if v is not None else None)
    conn.create_function('IF', 3, lambda c, a, b: a if c else b)
    conn.create_function('YEAR', 1, lambda v: _parse_dt(v).year if _parse_dt(v) else None)
    conn.create_function('MONTH', 1, lambda v: _parse_dt(v).month if _parse_dt(v) else None)
    conn.create_function('DAY', 1, lambda v: _parse_dt(v).day if _parse_dt(v) else None)
    conn.create_function('DATE', 1, lambda v: _parse_dt(v).date().isoformat() if _parse_dt(v) else None)

_CONNS = {}

def db_conn(name):
    name = (name or 'mysql').lower()
    c = _CONNS.get(name)
    if c is None:
        path = os.path.join(DATA_DIR, name + '.sqlite')
        c = sqlite3.connect(path, check_same_thread=False, isolation_level=None, timeout=30)
        c.execute('PRAGMA journal_mode=WAL'); c.execute('PRAGMA synchronous=NORMAL')
        register(c)
        _CONNS[name] = c
    return c

# ---------------------------------------------------------------- giao thuc

VARS = {
    'auto_increment_increment': '1', 'autocommit': 'ON', 'character_set_client': 'utf8', 'character_set_connection': 'utf8',
    'character_set_database': 'utf8', 'character_set_results': 'utf8', 'character_set_server': 'utf8', 'character_set_system': 'utf8',
    'collation_connection': 'utf8_general_ci', 'collation_database': 'utf8_general_ci', 'collation_server': 'utf8_general_ci',
    'init_connect': '', 'interactive_timeout': '28800', 'language': '/usr/share/mysql/english/', 'license': 'GPL',
    'lower_case_table_names': '1', 'max_allowed_packet': '16777216', 'net_buffer_length': '16384', 'net_write_timeout': '60',
    'query_cache_size': '0', 'query_cache_type': 'OFF', 'sql_mode': '', 'system_time_zone': 'UTC', 'time_zone': 'SYSTEM',
    'tx_isolation': 'REPEATABLE-READ', 'transaction_isolation': 'REPEATABLE-READ', 'version': '5.7.26-minimysql',
    'version_comment': 'minimysql (SQLite)', 'wait_timeout': '28800', 'performance_schema': 'OFF', 'have_query_cache': 'NO',
    'tx_read_only': '0', 'transaction_read_only': '0', 'session.tx_read_only': '0', 'session.auto_increment_increment': '1',
    'session.tx_isolation': 'REPEATABLE-READ', 'session.transaction_isolation': 'REPEATABLE-READ',
}

def lenenc(n):
    if n < 251: return bytes([n])
    if n < 1 << 16: return b'\xfc' + struct.pack('<H', n)
    if n < 1 << 24: return b'\xfd' + struct.pack('<I', n)[:3]
    return b'\xfe' + struct.pack('<Q', n)

def lstr(b):
    if isinstance(b, str): b = b.encode('utf8')
    return lenenc(len(b)) + b

class Handler(socketserver.BaseRequestHandler):
    def setup(self):
        self.seq = 0
        self.db = None
        self.last_id = 0

    def send(self, payload):
        hdr = struct.pack('<I', len(payload))[:3] + bytes([self.seq & 0xff])
        self.request.sendall(hdr + payload); self.seq += 1

    def recv(self):
        h = self._read(4)
        if not h: return None
        n = h[0] | h[1] << 8 | h[2] << 16; self.seq = h[3] + 1
        return self._read(n)

    def _read(self, n):
        buf = b''
        while len(buf) < n:
            d = self.request.recv(n - len(buf))
            if not d: return None
            buf += d
        return buf

    def ok(self, affected=0, last=0, info=b''):
        self.send(b'\x00' + lenenc(affected) + lenenc(last) + struct.pack('<HH', 2, 0) + info)

    def err(self, code, msg):
        self.send(b'\xff' + struct.pack('<H', code) + b'#HY000' + msg.encode('utf8', 'replace')[:400])

    def eof(self):
        self.send(b'\xfe' + struct.pack('<HH', 0, 2))

    def resultset(self, names, rows):
        types = []
        for k in range(len(names)):
            t = 253
            for r in rows:
                v = r[k]
                if v is None: continue
                t = 8 if isinstance(v, int) else 5 if isinstance(v, float) else 252 if isinstance(v, (bytes, bytearray)) else 253
                break
            types.append(t)
        self.send(lenenc(len(names)))
        for name, t in zip(names, types):
            cs = 63 if t in (8, 5, 252) else 33
            flags = 0x80 if t == 252 else 0
            self.send(lstr('def') + lstr(self.db or '') + lstr('') + lstr('') + lstr(name) + lstr(name) +
                      b'\x0c' + struct.pack('<HIBHB', cs, 0xffffff if t != 8 else 20, t, flags, 31 if t == 5 else 0) + b'\x00\x00')
        self.eof()
        for r in rows:
            out = b''
            for v in r:
                if v is None: out += b'\xfb'
                elif isinstance(v, (bytes, bytearray)): out += lstr(bytes(v))
                elif isinstance(v, float) and v.is_integer(): out += lstr(repr(v))
                else: out += lstr(str(v))
            self.send(out)
        self.eof()

    def handle(self):
        try:
            salt = os.urandom(20).replace(b'\x00', b'a')
            caps = 0xF7FF | (0x0008 << 16)
            hs = (b'\x0a' + (b'8.0.36\x00' if MYSQL8 else b'5.7.26-minimysql\x00') + struct.pack('<I', threading.get_ident() & 0xffff) + salt[:8] + b'\x00' +
                  struct.pack('<H', caps & 0xffff) + (b'\xff' if MYSQL8 else b'\x21') + struct.pack('<H', 2) + struct.pack('<H', caps >> 16) +
                  bytes([21]) + b'\x00' * 10 + salt[8:] + b'\x00' + (b'caching_sha2_password\x00' if MYSQL8 else b'mysql_native_password\x00'))
            self.seq = 0; self.send(hs)
            pkt = self.recv()
            if pkt is None: return
            self.db = parse_handshake_db(pkt)
            if MYSQL8 and not self.auth8(pkt, salt): return
            self.ok()
            while True:
                pkt = self.recv()
                if not pkt: return
                cmd = pkt[0]
                if cmd == 1: return
                if cmd == 14: self.ok(); continue
                if cmd == 2: self.db = pkt[1:].decode('utf8').strip('`'); self.ok(); continue
                if cmd == 3: self.query(pkt[1:].decode('utf8', 'replace')); continue
                self.err(1047, 'Lenh khong ho tro: %d' % cmd)
        except (ConnectionError, OSError):
            pass

    def auth8(self, pkt, salt):
        """Gia lap MySQL 8: tai khoan caching_sha2_password, bat buoc full auth qua RSA (khong SSL)."""
        caps = struct.unpack('<I', pkt[:4])[0]
        if not caps & 0x80000:
            self.err(1251, 'Client does not support authentication protocol requested by server; consider upgrading MySQL client'); return False
        global _RSA
        from cryptography.hazmat.primitives.asymmetric import rsa, padding
        from cryptography.hazmat.primitives import serialization, hashes
        with LOCK:
            if _RSA is None: _RSA = rsa.generate_private_key(public_exponent=65537, key_size=2048)
        self.send(b'\x01\x04')
        p = self.recv()
        if p != b'\x02': self.err(1045, 'Access denied (expected public key request)'); return False
        pem = _RSA.public_key().public_bytes(serialization.Encoding.PEM, serialization.PublicFormat.SubjectPublicKeyInfo)
        self.send(b'\x01' + pem)
        enc = self.recv()
        dec = _RSA.decrypt(enc, padding.OAEP(mgf=padding.MGF1(hashes.SHA1()), algorithm=hashes.SHA1(), label=None))
        pw = bytes(b ^ salt[i % 20] for i, b in enumerate(dec))
        if pw != (PASSWORD or '').encode() + b'\x00':
            self.err(1045, "Access denied for user (using password: YES)"); return False
        return True

    def query(self, sql):
        s = re.sub(r'^\s*(/\*.*?\*/\s*)*', '', sql, flags=re.S).strip().rstrip(';').strip()
        low = s.lower()
        if QUERY_LOG: QUERY_LOG.write('%s [%s] %s\n' % (_now(), self.db, s[:400])); QUERY_LOG.flush()
        try:
            if low.startswith('show variables'):
                m = re.search(r"like\s+'([^']*)'", s, re.I)
                pat = None if not m else re.compile('^' + re.escape(m.group(1)).replace('%', '.*').replace('_', '.') + '$', re.I)
                rows = [(k, v) for k, v in VARS.items() if '.' not in k and (pat is None or pat.match(k))]
                if MYSQL8: rows = [(k, {'character_set_server':'utf8mb4','collation_server':'utf8mb4_0900_ai_ci','version':'8.0.36'}.get(k, v)) for k, v in rows if k not in ('query_cache_size','query_cache_type','tx_isolation','tx_read_only','have_query_cache')]
                return self.resultset(['Variable_name', 'Value'], rows)
            if low.startswith('show collation'):
                return self.resultset(['Collation', 'Charset', 'Id', 'Default', 'Compiled', 'Sortlen'],
                    [('latin1_swedish_ci', 'latin1', 8, 'Yes', 'Yes', 1), ('utf8_general_ci', 'utf8', 33, 'Yes', 'Yes', 1),
                     ('binary', 'binary', 63, 'Yes', 'Yes', 1), ('utf8mb4_general_ci', 'utf8mb4', 45, 'Yes', 'Yes', 1)])
            if low.startswith('show warnings'):
                return self.resultset(['Level', 'Code', 'Message'], [])
            if low.startswith('show databases'):
                return self.resultset(['Database'], [(k,) for k in sorted(_CONNS)])
            if low.startswith('show tables'):
                rows = db_conn(self.db).execute("select name from sqlite_master where type='table'").fetchall()
                return self.resultset(['Tables_in_' + (self.db or '')], rows)
            if low.startswith(('set ', 'commit', 'rollback', 'start transaction', 'begin', 'lock ', 'unlock ', 'flush ', 'grant ', 'drop database', 'savepoint', 'release savepoint')):
                return self.ok()
            if low.startswith('use '):
                self.db = s[4:].strip().strip('`'); return self.ok()
            if low.startswith('create database'):
                name = re.findall(r'[`"]?(\w+)[`"]?', s[len('create database'):].replace('if not exists', '').replace('IF NOT EXISTS', ''))[0]
                db_conn(name); return self.ok(1)
            if re.match(r'(?i)select\s+@@', s) or re.match(r'(?i)select\s+database\(\)', s):
                names, vals = [], []
                for item in [x.strip() for x in s[6:].split(',')]:
                    alias = re.search(r'(?i)\s+as\s+(\w+)$', item)
                    expr = re.sub(r'(?i)\s+as\s+\w+$', '', item).strip()
                    if expr.lower() == 'database()': names.append(alias.group(1) if alias else expr); vals.append(self.db); continue
                    key = expr.lstrip('@').lower().replace('global.', '')
                    names.append(alias.group(1) if alias else expr); vals.append(VARS.get(key, VARS.get(key.replace('session.', ''), '')))
                return self.resultset(names, [tuple(vals)])
            if re.match(r'(?i)create\s+table', s):
                with LOCK:
                    c = db_conn(self.db)
                    for st in translate_create(s): c.execute(st)
                return self.ok()
            if re.match(r'(?i)(drop\s+table|alter\s+table|create\s+(unique\s+)?index|create\s+(procedure|trigger|view|function))', s):
                if low.startswith('drop table'):
                    with LOCK: db_conn(self.db).execute(emit(mysql_tokens(s)))
                return self.ok()
            q = translate_dml(s)
            q = self.qualify(q)
            with LOCK:
                cur = db_conn(self.db).cursor()
                cur.execute(q)
                if cur.description is not None:
                    names = [d[0] for d in cur.description]
                    rows = cur.fetchall()
                    return self.resultset(names, rows)
                aff = max(cur.rowcount, 0)
                if low.startswith(('insert', 'replace')): self.last_id = cur.lastrowid or 0
                return self.ok(aff, self.last_id if low.startswith(('insert', 'replace')) else 0)
        except sqlite3.IntegrityError as e:
            if VERBOSE: print('[minimysql] trung khoa:', s[:200], e)
            self.err(1062, 'Duplicate entry: %s' % e)
        except Exception as e:
            print('[minimysql] LOI SQL:', e, '\n   ', s[:300], file=sys.stderr)
            self.err(1064, str(e))

    def qualify(self, q):
        # "db.table" -> dung ATTACH: gan db khac vao ket noi hien tai
        for m in set(re.findall(r'(?i)\b(xj_\w+)\.', q)):
            c = db_conn(self.db)
            names = [r[1] for r in c.execute('PRAGMA database_list')]
            if m.lower() != (self.db or '').lower() and m.lower() not in names:
                with LOCK:
                    c.execute("ATTACH DATABASE ? AS %s" % m.lower(), (os.path.join(DATA_DIR, m.lower() + '.sqlite'),))
            if m.lower() == (self.db or '').lower():
                q = re.sub(r'(?i)\b%s\.' % m, '', q)
        return q

def parse_handshake_db(p):
    try:
        caps = struct.unpack('<I', p[:4])[0]
        i = 32
        j = p.index(b'\x00', i); i = j + 1               # user
        if caps & 0x8000:
            n = p[i]; i += 1 + n
        else:
            j = p.index(b'\x00', i); i = j + 1
        if caps & 0x0008 and i < len(p):
            j = p.index(b'\x00', i); return p[i:j].decode()
    except Exception:
        pass
    return None

# ---------------------------------------------------------------- nhap file .sql

def split_statements(text):
    out, cur, q, i = [], [], None, 0
    while i < len(text):
        c = text[i]
        if q:
            cur.append(c)
            if c == '\\' and i + 1 < len(text): cur.append(text[i+1]); i += 2; continue
            if c == q: q = None
        elif c in "'\"`": q = c; cur.append(c)
        elif c == '-' and text[i:i+2] == '--':
            j = text.find('\n', i); i = len(text) if j < 0 else j; continue
        elif c == '/' and text[i:i+2] == '/*':
            j = text.find('*/', i); i = len(text) if j < 0 else j + 2; continue
        elif c == ';':
            st = ''.join(cur).strip()
            if st: out.append(st)
            cur = []
        else: cur.append(c)
        i += 1
    st = ''.join(cur).strip()
    if st: out.append(st)
    return out

def subst_vars(st, vars_):
    toks = mysql_tokens(st)
    def rep(c):
        return re.sub(r'@(\w+)', lambda m: repr(vars_[m.group(1).lower()]) if isinstance(vars_.get(m.group(1).lower()), (int, float)) else ("'" + str(vars_.get(m.group(1).lower(), '')).replace("'", "''") + "'"), c)
    return emit(map_code(toks, rep)).replace('"', '`') if False else emit(map_code(toks, rep))

def import_sql(db, path):
    text = open(path, encoding='utf-8-sig', errors='replace').read()
    cur_db = db; n = 0; vars_ = {}
    for st in split_statements(text):
        low = st.lower()
        m = re.match(r'(?is)select\s+(.*?)\s+into\s+@(\w+)\s*(from\s+.*)?$', st)
        if m:
            q = 'SELECT ' + m.group(1) + ((' ' + m.group(3)) if m.group(3) else '')
            vars_[m.group(2).lower()] = db_conn(cur_db).execute(translate_dml(subst_vars(q, vars_))).fetchone()[0]; continue
        m = re.match(r'(?is)set\s+@(\w+)\s*=\s*(.*)$', st)
        if m:
            vars_[m.group(1).lower()] = db_conn(cur_db).execute(translate_dml('SELECT ' + subst_vars(m.group(2), vars_))).fetchone()[0]; continue
        if '@' in st and not low.startswith('set '): st = subst_vars(st, vars_); low = st.lower()
        if low.startswith('select'):
            print('[minimysql]', db_conn(cur_db).execute(translate_dml(st)).fetchall()); continue
        if low.startswith('use '): cur_db = st[4:].strip().strip('`').strip(); continue
        if low.startswith(('set ', 'lock ', 'unlock ', 'create database')):
            if low.startswith('create database'): db_conn(re.findall(r'`?(\w+)`?\s*(/\*|default|$)', st[15:].replace('/*!32312 IF NOT EXISTS*/', ''), re.I)[0][0])
            continue
        c = db_conn(cur_db)
        if low.startswith('drop table'):
            c.execute(emit(mysql_tokens(st))); continue
        if low.startswith('create table'):
            for s2 in translate_create(st): c.execute(s2)
            n += 1; continue
        c.execute(translate_dml(st))
    print('[minimysql] nhap %s -> %s: %d bang' % (path, db, n))

def main():
    global DATA_DIR, VERBOSE, QUERY_LOG
    ap = argparse.ArgumentParser()
    ap.add_argument('--data', default='mysql_data'); ap.add_argument('--port', type=int, default=3306)
    ap.add_argument('--import', dest='imports', action='append', default=[], help='db:file.sql')
    ap.add_argument('--mysql8', action='store_true')
    ap.add_argument('--password')
    ap.add_argument('--verbose', action='store_true'); ap.add_argument('--log')
    a = ap.parse_args()
    global MYSQL8, PASSWORD
    PASSWORD = None
    DATA_DIR = a.data; VERBOSE = a.verbose; MYSQL8 = a.mysql8; PASSWORD = a.password
    os.makedirs(DATA_DIR, exist_ok=True)
    if a.log: QUERY_LOG = open(a.log, 'a', encoding='utf8')
    for spec in a.imports:
        db, f = spec.split(':', 1); import_sql(db, f)
    socketserver.ThreadingTCPServer.allow_reuse_address = True
    srv = socketserver.ThreadingTCPServer(('127.0.0.1', a.port), Handler)
    srv.daemon_threads = True
    print('[minimysql] dang chay 127.0.0.1:%d, du lieu: %s' % (a.port, os.path.abspath(DATA_DIR)), flush=True)
    srv.serve_forever()

if __name__ == '__main__':
    main()
