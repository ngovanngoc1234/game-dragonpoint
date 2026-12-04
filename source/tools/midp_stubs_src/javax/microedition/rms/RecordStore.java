package javax.microedition.rms;public class RecordStore{
public static void deleteRecordStore(String n)throws RecordStoreException,RecordStoreNotFoundException{}
public static RecordStore openRecordStore(String n,boolean c)throws RecordStoreException,RecordStoreFullException,RecordStoreNotFoundException{return null;}
public void closeRecordStore()throws RecordStoreNotOpenException,RecordStoreException{}
public static String[] listRecordStores(){return null;}public String getName()throws RecordStoreNotOpenException{return null;}
public int getNumRecords()throws RecordStoreNotOpenException{return 0;}public int getSize()throws RecordStoreNotOpenException{return 0;}public int getSizeAvailable()throws RecordStoreNotOpenException{return 0;}
public int getNextRecordID()throws RecordStoreNotOpenException,RecordStoreException{return 0;}
public int addRecord(byte[] d,int o,int n)throws RecordStoreNotOpenException,RecordStoreException,RecordStoreFullException{return 0;}
public void deleteRecord(int id)throws RecordStoreNotOpenException,InvalidRecordIDException,RecordStoreException{}
public int getRecordSize(int id)throws RecordStoreNotOpenException,InvalidRecordIDException,RecordStoreException{return 0;}
public int getRecord(int id,byte[] b,int o)throws RecordStoreNotOpenException,InvalidRecordIDException,RecordStoreException{return 0;}
public byte[] getRecord(int id)throws RecordStoreNotOpenException,InvalidRecordIDException,RecordStoreException{return null;}
public void setRecord(int id,byte[] d,int o,int n)throws RecordStoreNotOpenException,InvalidRecordIDException,RecordStoreException,RecordStoreFullException{}
public RecordEnumeration enumerateRecords(RecordFilter f,RecordComparator c,boolean k)throws RecordStoreNotOpenException{return null;}}