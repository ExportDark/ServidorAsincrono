package servidorasincrono.ServidorMulti;

import Datos.UsuarioDao;
import Servicio.Mensaje;
import Servicio.Sesion;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.List;

public class UnCliente implements Runnable {

    private final Socket socket;
    private final DataInputStream entrada;
    private final DataOutputStream salida;
    private String id;
    private final Sesion sesion;
    private final Mensaje mensaje;
    private boolean estaJugando;
    private String grupo = "TODOS";
    private List<String> grupos;
    UsuarioDao ud = new UsuarioDao();

    public void setGrupo(String grupo) {
        this.grupo = grupo;
    }

    public String getGrupo() {
        return grupo;
    }

    public void setGrupos(List<String> grupos) {
        this.grupos = grupos;
    }

    public List<String> getGrupos() {
        return grupos;
    }
    public void quitarGrupo(String grupo){
        this.grupos.remove(grupo);
    }
    public void agregarGrupo(String grupo){
        this.grupos.add(grupo);
    }
    public UnCliente(Socket socket, String id) throws IOException {
        this.socket = socket;
        this.salida = new DataOutputStream(socket.getOutputStream());
        this.entrada = new DataInputStream(socket.getInputStream());
        this.id = id;
        sesion = new Sesion(this);
        mensaje = new Mensaje(this, sesion);
    }

    public void asignarEstaJugando(boolean estaJugando) {
        this.estaJugando = estaJugando;
    }

    public boolean estaJugando() {
        return this.estaJugando;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getId() {
        return this.id;
    }

    public DataInputStream entrada() {
        return this.entrada;
    }

    public DataOutputStream salida() {
        return this.salida;
    }

    @Override
    public void run() {
        UnCliente cliente = ServidorMulti.clientes.get(id);
        try {
            while (true) {
                // Si está jugando, no proceses mensajes del chat
                if (estaJugando) {
                    Thread.sleep(500); // Evita alto consumo de CPU mientras espera
                    continue;
                }
                sesion.mostrarMenu();
                String mensajito = entrada().readUTF();
                mensaje.procesarMensaje(mensajito);
            }

        } catch (IOException ex) {
            System.getLogger(UnCliente.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        } catch (InterruptedException ex) {
            System.getLogger(UnCliente.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
}
