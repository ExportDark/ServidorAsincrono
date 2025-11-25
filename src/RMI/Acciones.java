package RMI;
import java.rmi.Remote;
import java.rmi.RemoteException;

public interface Acciones extends Remote {
    String saludar(String nombre) throws RemoteException;
    void actoMalevolente(String texto)throws RemoteException;
    
}
