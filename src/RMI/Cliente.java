package RMI;

import RMI.Acciones;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class Cliente {
    public static void main(String[] args) throws Exception {
        Registry registry = LocateRegistry.getRegistry("localhost", 1099);
        Acciones servicio = (Acciones) registry.lookup("Servicio");

        System.out.println(servicio.saludar("milton"));
        servicio.actoMalevolente("TontoPollas");
    }
}
