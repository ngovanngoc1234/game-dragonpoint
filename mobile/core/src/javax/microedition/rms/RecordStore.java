package javax.microedition.rms;

import java.io.*;
import java.util.*;

/**
 * RecordStore luu file: %APPDATA%/LongTinhHD/rms/<ten>.rms (desktop), thu muc rieng cua ung dung (Android/iOS).
 * Chi dung java.io.File: iOS (RoboVM) khong co day du java.nio.file.
 */
public class RecordStore {
  static File DIR = new File(System.getProperty("lt.rms", defaultRoot() + "/LongTinhHD/rms"));
  private static final Map<String, RecordStore> OPEN = new HashMap<>();
  final String name;
  final TreeMap<Integer, byte[]> recs = new TreeMap<>();
  int next = 1, opens;

  private static String defaultRoot() {
    String a = null;
    try { a = System.getenv("APPDATA"); } catch (Throwable e) { }
    return a != null ? a : System.getProperty("user.home", ".");
  }

  public static void setDir(File d) { DIR = d; synchronized (OPEN) { OPEN.clear(); } }

  private RecordStore(String n) { name = n; }

  private File file() { return new File(DIR, name.replaceAll("[^A-Za-z0-9_.-]", "_") + ".rms"); }

  private void load() throws IOException {
    File f = file();
    if (!f.exists()) return;
    try (DataInputStream in = new DataInputStream(new BufferedInputStream(new FileInputStream(f)))) {
      next = in.readInt();
      int n = in.readInt();
      for (int i = 0; i < n; i++) { int id = in.readInt(); byte[] b = new byte[in.readInt()]; in.readFully(b); recs.put(id, b); }
    }
  }

  private void save() throws RecordStoreException {
    try {
      if (!DIR.isDirectory() && !DIR.mkdirs()) throw new IOException("khong tao duoc " + DIR);
      File f = file(), tmp = new File(DIR, f.getName() + ".tmp");
      try (DataOutputStream o = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(tmp)))) {
        o.writeInt(next); o.writeInt(recs.size());
        for (Map.Entry<Integer, byte[]> e : recs.entrySet()) { o.writeInt(e.getKey()); o.writeInt(e.getValue().length); o.write(e.getValue()); }
      }
      if (!tmp.renameTo(f)) { f.delete(); if (!tmp.renameTo(f)) throw new IOException("khong ghi duoc " + f); }
    } catch (IOException e) { throw new RecordStoreException(e.toString()); }
  }

  public static void deleteRecordStore(String n) throws RecordStoreException, RecordStoreNotFoundException {
    synchronized (OPEN) {
      OPEN.remove(n);
      File f = new RecordStore(n).file();
      if (!f.exists()) throw new RecordStoreNotFoundException(n);
      if (!f.delete()) throw new RecordStoreException("khong xoa duoc " + f);
    }
  }

  public static RecordStore openRecordStore(String n, boolean c) throws RecordStoreException, RecordStoreFullException, RecordStoreNotFoundException {
    synchronized (OPEN) {
      RecordStore r = OPEN.get(n);
      if (r == null) {
        r = new RecordStore(n);
        boolean exists = r.file().exists();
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
    String[] fs = DIR.list();
    if (fs == null) return null;
    List<String> l = new ArrayList<>();
    for (String s : fs) if (s.endsWith(".rms")) l.add(s.substring(0, s.length() - 4));
    return l.isEmpty() ? null : l.toArray(new String[0]);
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
    if (c != null) Collections.sort(ids, (a, b) -> { int r = c.compare(recs.get(a), recs.get(b)); return r == RecordComparator.PRECEDES ? -1 : r == RecordComparator.FOLLOWS ? 1 : 0; });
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
