package RMI;

import java.io.IOException;
import java.net.UnknownHostException;
import java.rmi.Remote;
import java.rmi.RemoteException;

public interface Acciones extends Remote {
    String saludar(String nombre) throws RemoteException;
    void actoMalevolente() throws RemoteException,IOException,UnknownHostException,InterruptedException;
    
}
