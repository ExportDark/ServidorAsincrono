package Servicio;

import Datos.GrupoDao;
import Dominio.Grupo;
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
            }return "no eres miembro de "+ grupo;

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

    public boolean entrarGrupo(String mensaje) {
        String grupo = mensaje.split(" ")[1];
        if (gd.existeGrupo(grupo)) {
            gd.insertarUsuarioGrupo(cliente.getId(), gd.obtenerGrupo(grupo));
            return true;
        }
        return false;
    }

    public String salirGrupo(String mensaje) {
        String grupo = mensaje.split(" ")[1];
        if (gd.existeGrupo(grupo)) {
            gd.eliminarUsuarioGrupo(cliente.getId(), gd.obtenerGrupo(grupo));
            return "saliste del grupo " + grupo;
        }
        return "grupo no existe";
    }

    public List<String> listarMisGrupos() {
        return gd.listarMisGrupos(cliente.getId());
    }

    public boolean insertarMensajeGrupo(String mensaje) {
        return gd.insertarMensajeGrupo(cliente.getId(),cliente.getGrupo(),mensaje);
    }

    String listarMensajesGrupo(String grupo) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}
