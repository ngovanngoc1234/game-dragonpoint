package javax.rmi;

import java.rmi.NoSuchObjectException;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

/**
 * Lop thay the cho javax.rmi.PortableRemoteObject (da bi xoa tu Java 11).
 * Tren Java 8 lop goc trong JDK duoc uu tien, lop nay khong duoc dung toi.
 * Xuat doi tuong qua RMI/JRMP (giong cach game server dang dung: Naming.rebind).
 */
public class PortableRemoteObject extends UnicastRemoteObject {
    private static final long serialVersionUID = 1L;

    protected PortableRemoteObject() throws RemoteException { super(); }



    public static Object narrow(Object narrowFrom, Class<?> narrowTo) { return narrowFrom; }


    public static void connect(Remote target, Remote source) {}
}
