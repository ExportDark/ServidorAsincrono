package RMI;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class Servidor {
    public static void main(String[] args) throws Exception {
        Acciones obj = new AccionImpl();
        Registry registry = LocateRegistry.createRegistry(1099);
        registry.rebind("Servicio", obj);
        System.out.println("Servidor listo");
    }
}
