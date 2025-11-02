package servidorasincrono.ServidorMulti;

import Datos.GrupoDao;
import Datos.UsuarioDao;
import Dominio.Grupo;
import Dominio.Usuario;
import Dominio.UsuarioGrupo;
import com.mysql.cj.protocol.x.Notice;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import servidorasincrono.ServidorMulti.UnCliente;

public class ServidorMulti {

    public static HashMap<String, UnCliente> clientes = new HashMap<>();
    static int contador;
    private static Thread hilo;

    public static synchronized void cambiarIdCliente(String idAntiguo, String idNuevo) {
        UnCliente cliente = clientes.remove(idAntiguo);
        if (cliente != null) {
            cliente.setId(idNuevo);
            clientes.put(idNuevo, cliente);
            System.out.println("Cliente " + idAntiguo + " ahora es " + idNuevo);
        }
    }

    public static synchronized void eliminarIdCliente(String id) {
        clientes.remove(id);
    }

    public static synchronized void dormirHilo() throws InterruptedException {
        hilo.sleep(20000000);
    }

    public static synchronized void despertarHilo() throws InterruptedException {
        hilo.notify();
    }

    public static void main(String[] args) throws IOException {
        ServerSocket servidorSocket = new ServerSocket(8080);
        contador = 0;
        while (true) {
            Socket s = servidorSocket.accept();
            UnCliente unCliente = new UnCliente(s, Integer.toString(contador));
            hilo = new Thread(unCliente);
            clientes.put(Integer.toString(contador), unCliente);
            hilo.start();
            System.out.println("Cliente: " + contador);
            contador++;
        }

    }

}
