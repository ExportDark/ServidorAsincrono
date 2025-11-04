package Servicio;

import Datos.BloqueoDao;
import Datos.UsuarioDao;
import Dominio.Bloqueo;
import java.util.List;
import servidorasincrono.ServidorMulti.UnCliente;

public class ServicioUsuarios {

    private UnCliente cliente;

    public ServicioUsuarios(UnCliente cliente) {
        this.cliente = cliente;
    }

    public String bloquearUsuario(String mensaje) {
        String partes[] = mensaje.split(" ");
        BloqueoDao x = new BloqueoDao();
        Bloqueo b = new Bloqueo(cliente.getId(), partes[1]);
        UsuarioDao ud = new UsuarioDao();
        if (!x.estaBloqueado(b)) {
            if (!partes[1].equals(cliente.getId())) {
                if (ud.existeUsuario(partes[1]) != null) {
                    x.bloquear(new Bloqueo(cliente.getId(), partes[1]));
                    return "usuario bloqueado " + partes[1];
                }
                return "usuario no existe";
            }
            return "eres tu mismo";
        }
        return "usuario ya bloqueado";
    }

    public String desbloquearUsuario(String mensaje) {
        String partes[] = mensaje.split(" ");
        BloqueoDao x = new BloqueoDao();
        Bloqueo b = new Bloqueo(cliente.getId(), partes[1]);
        UsuarioDao ud = new UsuarioDao();
        if (x.estaBloqueado(b)) {
            if (ud.existeUsuario(partes[1]) != null) {
                x.desbloquear(new Bloqueo(cliente.getId(), partes[1]));
                return "usuario desbloqueado " + partes[1];
            }
            return "usuario no existe";
        }
        return "usuario no esta bloqueado";

    }

    public String listarBloqueados() {
        List<Bloqueo> lista = new BloqueoDao().listarBloqueados(new Bloqueo(cliente.getId(), ""));
        StringBuilder bloqueados = new StringBuilder();
        for (Bloqueo b : lista) {
            bloqueados.append(b.getPablo() + "\n");
        }
        return bloqueados.toString();
    }

    public String agregarAmigo(String mensaje) {
        return "";
    }

    public String eliminarAmigo(String mensaje) {
        return "";
    }
}
