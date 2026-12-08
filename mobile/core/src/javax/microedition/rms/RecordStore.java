package javax.microedition.rms;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/** RecordStore luu file: %APPDATA%/LongTinhHD/rms/<ten>.rms */
public class RecordStore {
  static Path DIR = Paths.get(System.getProperty("lt.rms", System.getenv().getOrDefault("APPDATA", System.getProperty("user.home")) + "/LongTinhHD/rms"));
  private static final Map<String, RecordStore> OPEN = new HashMap<>();
  final String name;
  final TreeMap<Integer, byte[]> recs = new TreeMap<>();
  int next = 1, opens;

  public static void setDir(Path p) { DIR = p; synchronized (OPEN) { OPEN.clear(); } }

  private RecordStore(String n) { name = n; }

  private Path file() { return DIR.resolve(name.replaceAll("[^A-Za-z0-9_.-]", "_") + ".rms"); }

  private void load() throws IOException {
    Path f = file();
    if (!Files.exists(f)) return;
    try (DataInputStream in = new DataInputStream(new BufferedInputStream(Files.newInputStream(f)))) {
      next = in.readInt();
      int n = in.readInt();
      for (int i = 0; i < n; i++) { int id = in.readInt(); byte[] b = new byte[in.readInt()]; in.readFully(b); recs.put(id, b); }
    }
  }

  private void save() throws RecordStoreException {
    try {
      Files.createDirectories(DIR);
      Path tmp = file().resolveSibling(file().getFileName() + ".tmp");
      try (DataOutputStream o = new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(tmp)))) {
        o.writeInt(next); o.writeInt(recs.size());
        for (Map.Entry<Integer, byte[]> e : recs.entrySet()) { o.writeInt(e.getKey()); o.writeInt(e.getValue().length); o.write(e.getValue()); }
      }
      Files.move(tmp, file(), StandardCopyOption.REPLACE_EXISTING);
    } catch (IOException e) { throw new RecordStoreException(e.toString()); }
  }

  public static void deleteRecordStore(String n) throws RecordStoreException, RecordStoreNotFoundException {
    synchronized (OPEN) {
      OPEN.remove(n);
      try { if (!Files.deleteIfExists(new RecordStore(n).file())) throw new RecordStoreNotFoundException(n); }
      catch (IOException e) { throw new RecordStoreException(e.toString()); }
    }
  }

  public static RecordStore openRecordStore(String n, boolean c) throws RecordStoreException, RecordStoreFullException, RecordStoreNotFoundException {
    synchronized (OPEN) {
      RecordStore r = OPEN.get(n);
      if (r == null) {
        r = new RecordStore(n);
        boolean exists = Files.exists(r.file());
        if (!exists && !c) throw new RecordStoreNotFoundException(n);
        try { r.load(); } catch (IOException e) { throw new RecordStoreException(e.toString()); }
        if (!exists) r.save();
        OPEN.put(n, r);
      }
      r.opens++;
      return r;
    }
  }

  public void closeRecordStore() throws RecordStoreNotOpenException, RecordStoreException {
    synchronized (OPEN) {
      if (opens <= 0) throw new RecordStoreNotOpenException(name);
      if (--opens == 0) OPEN.remove(name);
    }
  }

  private void chk() throws RecordStoreNotOpenException { if (opens <= 0) throw new RecordStoreNotOpenException(name); }

  public static String[] listRecordStores() {
    try (DirectoryStream<Path> ds = Files.newDirectoryStream(DIR, "*.rms")) {
      List<String> l = new ArrayList<>();
      for (Path p : ds) { String s = p.getFileName().toString(); l.add(s.substring(0, s.length() - 4)); }
      return l.isEmpty() ? null : l.toArray(new String[0]);
    } catch (IOException e) { return null; }
  }

  public String getName() throws RecordStoreNotOpenException { chk(); return name; }
  public synchronized int getNumRecords() throws RecordStoreNotOpenException { chk(); return recs.size(); }
  public synchronized int getSize() throws RecordStoreNotOpenException { chk(); int s = 0; for (byte[] b : recs.values()) s += b.length; return s; }
  public int getSizeAvailable() throws RecordStoreNotOpenException { chk(); return 1 << 20; }
  public synchronized int getNextRecordID() throws RecordStoreNotOpenException, RecordStoreException { chk(); return next; }

  public synchronized int addRecord(byte[] d, int o, int n) throws RecordStoreNotOpenException, RecordStoreException, RecordStoreFullException {
    chk();
    int id = next++;
    recs.put(id, d == null ? new byte[0] : Arrays.copyOfRange(d, o, o + n));
    save();
    return id;
  }

  public synchronized void deleteRecord(int id) throws RecordStoreNotOpenException, InvalidRecordIDException, RecordStoreException {
    chk();
    if (recs.remove(id) == null) throw new InvalidRecordIDException();
    save();
  }

  private byte[] rec(int id) throws InvalidRecordIDException {
    byte[] b = recs.get(id);
    if (b == null) throw new InvalidRecordIDException();
    return b;
  }

  public synchronized int getRecordSize(int id) throws RecordStoreNotOpenException, InvalidRecordIDException, RecordStoreException { chk(); return rec(id).length; }

  public synchronized int getRecord(int id, byte[] b, int o) throws RecordStoreNotOpenException, InvalidRecordIDException, RecordStoreException {
    chk(); byte[] r = rec(id); System.arraycopy(r, 0, b, o, r.length); return r.length;
  }

  public synchronized byte[] getRecord(int id) throws RecordStoreNotOpenException, InvalidRecordIDException, RecordStoreException {
    chk(); byte[] r = rec(id); return r.length == 0 ? null : r.clone();
  }

  public synchronized void setRecord(int id, byte[] d, int o, int n) throws RecordStoreNotOpenException, InvalidRecordIDException, RecordStoreException, RecordStoreFullException {
    chk(); rec(id); recs.put(id, Arrays.copyOfRange(d, o, o + n)); save();
  }

  public synchronized RecordEnumeration enumerateRecords(RecordFilter f, RecordComparator c, boolean k) throws RecordStoreNotOpenException {
    chk();
    List<Integer> ids = new ArrayList<>();
    for (Map.Entry<Integer, byte[]> e : recs.entrySet()) if (f == null || f.matches(e.getValue())) ids.add(e.getKey());
    if (c != null) ids.sort((a, b) -> { int r = c.compare(recs.get(a), recs.get(b)); return r == RecordComparator.PRECEDES ? -1 : r == RecordComparator.FOLLOWS ? 1 : 0; });
    final RecordStore rs = this;
    return new RecordEnumeration() {
      int pos = 0;
      public int numRecords() { return ids.size(); }
      public byte[] nextRecord() throws InvalidRecordIDException, RecordStoreNotOpenException, RecordStoreException { return rs.getRecord(nextRecordId()); }
      public int nextRecordId() throws InvalidRecordIDException { if (pos >= ids.size()) throw new InvalidRecordIDException(); return ids.get(pos++); }
      public byte[] previousRecord() throws InvalidRecordIDException, RecordStoreNotOpenException, RecordStoreException { return rs.getRecord(previousRecordId()); }
      public int previousRecordId() throws InvalidRecordIDException { if (pos <= 0) throw new InvalidRecordIDException(); return ids.get(--pos); }
      public boolean hasNextElement() { return pos < ids.size(); }
      public boolean hasPreviousElement() { return pos > 0; }
      public void reset() { pos = 0; }
      public void rebuild() {}
      public void keepUpdated(boolean k) {}
      public boolean isKeptUpdated() { return false; }
      public void destroy() {}
    };
  }
}
