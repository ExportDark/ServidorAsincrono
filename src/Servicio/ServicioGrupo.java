package Servicio;

import Datos.GrupoDao;
import Dominio.Grupo;
import Dominio.MensajeGrupo;
import java.io.IOException;
import java.util.List;
import servidorasincrono.ServidorMulti.UnCliente;

public class ServicioGrupo {

    private UnCliente cliente;
    private GrupoDao gd = new GrupoDao();

    public ServicioGrupo(UnCliente cliente) {
        this.cliente = cliente;
    }

    public boolean esMiembro(String grupo) {
        return listarMisGrupos().contains(grupo);
    }

    public String grupo(String mensaje) {
        String grupo = mensaje.split(" ")[1];
        if (gd.existeGrupo(grupo)) {
            if (esMiembro(grupo)) {
                cliente.setGrupo(grupo);
                return "en grupo: " + grupo;
            }
            return "no eres miembro de " + grupo;

        }
        return "grupo no existe";
    }

    public List<Grupo> mostrarGrupos() {
        return gd.listarGrupos();
    }

    public String crearGrupo(String mensaje) {
        String grupo = mensaje.split(" ")[1];
        if (!gd.existeGrupo(grupo)) {
            gd.insertarGrupo(new Grupo(grupo, cliente.getId()));
            return "grupo " + grupo + " creado";
        }
        return "grupo ya existe";
    }

    public String eliminarGrupo(String mensaje) {
        String grupo = mensaje.split(" ")[1];
        if (gd.existeGrupo(grupo)) {
            gd.eliminarGrupo(grupo);
            return "grupo " + grupo + " eliminado";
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

    public void entrarGrupo(String mensaje) throws IOException {
        String grupo = mensaje.split(" ")[1];
        if (cliente.getGrupos().contains(grupo)) {
            cliente.salida().writeUTF("ya formas parte de este grupo");
            return;
        }
        if (gd.existeGrupo(grupo)) {
            gd.insertarUsuarioGrupo(cliente.getId(), gd.obtenerGrupo(grupo));
            cliente.agregarGrupo(grupo);
            cliente.salida().writeUTF("entraste al grupo "+grupo);
            for (MensajeGrupo x : listarMensajesGrupo(grupo)) {
                cliente.salida().writeUTF("[" + grupo + "]" + x.getUsuario() + " -> " + x.getMensaje());
            }
            return;
        }
        cliente.salida().writeUTF("grupo "+grupo+" no encontrado");
    }

    public String salirGrupo(String mensaje) {
        String grupo = mensaje.split(" ")[1];
        if (!cliente.getGrupos().contains(grupo)) {
            return "no eres miembro de este grupo";
        }if (grupo.equals("TODOS")) {
            return "accion denegada";
        }
        if (gd.existeGrupo(grupo)) {
            gd.eliminarUsuarioGrupo(cliente.getId(), gd.obtenerGrupo(grupo));
            cliente.quitarGrupo(grupo);
            return "saliste del grupo " + grupo;
        }
        return "grupo no existe";
    }

    public List<String> listarMisGrupos() {
        return gd.listarMisGrupos(cliente.getId());
    }

    public void insertarMensajeGrupo(String mensaje) {
        gd.insertarMensajeGrupo(cliente.getId(), cliente.getGrupo(), mensaje);

    }

    public List<MensajeGrupo> listarMensajesGrupo(String grupo) {
        return gd.listarMensajesGrupo(grupo);
    }
}
