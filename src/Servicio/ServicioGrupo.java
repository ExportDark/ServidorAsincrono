package Servicio;

import Datos.GrupoDao;
import Dominio.Grupo;
import Dominio.Usuario;
import java.util.List;
import servidorasincrono.ServidorMulti.UnCliente;

public class ServicioGrupo {

    private UnCliente cliente;
    private GrupoDao gd = new GrupoDao();

    public ServicioGrupo(UnCliente cliente) {
        this.cliente = cliente;
    }

    public String grupo(String mensaje) {
        //switch grupo (enviar mensajes solo grupo)
        if (true) {
            cliente.setGrupo(mensaje);
            return "en grupo: " + mensaje;
        }
        return "grupo no existe";
    }

    public List<Grupo> mostrarGrupos() {
        return gd.listarGrupos();
    }

    public String crearGrupo(String mensaje) {
        if (!gd.existeGrupo(mensaje)) {
            gd.insertarGrupo(new Grupo(mensaje, cliente.getId()));
            return "grupo " + mensaje + " creado";
        }
        return "grupo ya existe";
    }

    public String eliminarGrupo(String mensaje) {
        if (gd.existeGrupo(mensaje)) {
            gd.eliminarGrupo(mensaje);
            return "grupo " + mensaje + " eliminado";
        }
        return "grupo no existe";
    }

    public String cambiarNombreGrupo(String mensaje) {
        if (gd.existeGrupo(mensaje)) {
            //gd.actualizarGrupo()
            return "nombre " + mensaje + " cambio a " + mensaje;
        }
        return "grupo no existe";
    }

    public String entrarGrupo(String mensaje) {
        String partes[] = mensaje.split(" ");
        if (gd.existeGrupo(partes[1])) {
            gd.insertarUsuarioGrupo(cliente.getId(), gd.obtenerGrupo(partes[1]));
            return "entraste al grupo " + partes[1];
        }
        return "grupo no existe";
    }

    public String salirGrupo(String mensaje) {
        String partes[] = mensaje.split(" ");
        if (gd.existeGrupo(partes[1])) {
            gd.eliminarUsuarioGrupo(cliente.getId(), gd.obtenerGrupo(partes[1]));
            return "saliste del grupo " + partes[1];
        }
        return "grupo no existe";
    }
}

