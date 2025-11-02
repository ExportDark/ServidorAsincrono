package Servicio;

import Datos.BloqueoDao;
import Datos.GatoDao;
import Datos.GrupoDao;
import Datos.UsuarioDao;
import Dominio.Bloqueo;
import Dominio.Grupo;
import Dominio.InvitacionGato;
import Dominio.Usuario;
import com.mysql.cj.conf.PropertyKey;
import java.io.IOException;
import java.util.List;
import servidorasincrono.ServidorMulti.ServidorMulti;
import servidorasincrono.ServidorMulti.UnCliente;

public class Mensaje {

    private final UnCliente cliente;
    private final Sesion sesion;

    public Mensaje(UnCliente cliente, Sesion sesion) {
        this.cliente = cliente;
        this.sesion = sesion;
    }

    public void procesarMensaje(String mensaje) throws IOException {
        //cambiar a switch
        if (cliente.estaJugando()) {
            return;
        }
        if (!sesion.esInvitado() || sesion.getMensajesRestantes() > 0) {
            if (mensaje.split(" ")[0].equals("/b")) {
                cliente.salida().writeUTF(bloquearUsuario(mensaje));
                return;
            }
            if (mensaje.split(" ")[0].equals("/ub")) {
                cliente.salida().writeUTF(desbloquearUsuario(mensaje));
                return;
            }
            if (mensaje.split(" ")[0].equals("/lb")) {
                cliente.salida().writeUTF(listarBloqueados());
            }
            if (mensaje.startsWith("@")) {
                enviarUMcast(mensaje);
                sesion.consumirMensaje();
                return;
            }
            if (mensaje.split(" ")[0].equals("/g")) {
                invitarGato(mensaje.split(" ")[1]);
                return;
            }
            if (mensaje.split(" ")[0].equals("/ga")) {
                aceptarGato(mensaje.split(" ")[1]);
                return;
            }
            if (mensaje.split(" ")[0].equals("/r")) {
                cliente.salida().writeUTF(new GatoDao().gatoRanking().toString());
                return;
            }
            if (mensaje.split(" ")[0].equals("/comp")) {
                String usuario = mensaje.split(" ")[1];
                UnCliente destino = ServidorMulti.clientes.get(usuario);
                if (destino != null) {
                    cliente.salida().writeUTF(new GatoDao().compararWinrate(cliente.getId(), usuario));
                    return;
                }
                cliente.salida().writeUTF("usuario no encontrado");
                return;
            }
            if (mensaje.split(" ")[0].equals("/mg")) {
                String grupo = mensaje.split(" ")[1];
                GrupoDao gd = new GrupoDao();
                if (gd.obtenerGrupo(grupo) != null) {
                    cliente.salida().writeUTF(gd.obtenerGrupo(grupo).toString());

                    for (UnCliente c : ServidorMulti.clientes.values()) {
                        if (!c.getId().equals(cliente.getId())) {
                            //excepto gente bloqueada
                            if (!new BloqueoDao().comuniacionBloqueada(new Bloqueo(cliente.getId(), c.getId()))) {
                                for (Usuario u : gd.obtenerGrupo(grupo).getMiembros()) {
                                    if (u.getUsername().equals(c.getId())) {
                                        c.salida().writeUTF("["+grupo+"] "+cliente.getId()+" -> "+mensaje.substring(4 + grupo.length()));
                                    }
                                }

                            }
                        }
                    }
                }
                return;
            }
            if (mensaje.split(" ")[0].equals("/grupo")) {
                //mostrar todos los grupos disponibles
                GrupoDao gd = new GrupoDao();
                String opciones = mensaje.contains(" ") ? mensaje.split(" ")[1] : "";
                if (gd.existeGrupo(opciones)) {//unirse a un grupo
                    gd.insertarUsuarioGrupo(cliente.getId(), gd.obtenerGrupo(opciones));
                    return;
                }
                if (!opciones.isBlank()) {//agregar nuevo grupo
                    gd.insertarGrupo(new Grupo(opciones, cliente.getId()));
                    gd.insertarUsuarioGrupo(cliente.getId(), gd.obtenerGrupo(opciones));
                    return;
                }
                cliente.salida().writeUTF(gd.listarGrupos().toString());

                return;
            }

            if (mensaje.split(" ")[0].toLowerCase().equals("/exit")) {
                sesion.cerrarSesion();
                return;
            }
            enviarBroadcast(mensaje); // <- TODOS
            sesion.consumirMensaje();
            return;
        }
        cliente.salida().writeUTF("prueba agotada");
        sesion.setMenuInicio(true);
        sesion.setInvitado(true);
    }

    private void aceptarGato(String usuario) throws IOException {
        UnCliente invitador = ServidorMulti.clientes.get(usuario);
        if (invitador != null) {
            List<InvitacionGato> li = new InvitacionGato().getListaInvitaciones();
            cliente.salida().writeUTF(li.toString() + " : " + li.size());
            for (InvitacionGato ig : li) {
                cliente.salida().writeUTF(ig.getPedro() + " - " + ig.getPablo());
                if (ig.getPedro().equals(invitador.getId()) && ig.getPablo().equals(cliente.getId())) {
                    invitador.salida().writeUTF("invitacion aceptada :" + cliente.getId());
                    cliente.asignarEstaJugando(true);
                    invitador.asignarEstaJugando(true);
                    new jugarGato(invitador, cliente);
                    return;
                }
            }
            cliente.salida().writeUTF("sin invitaciones pendientes");
            return;
        }

        cliente.salida().writeUTF("usuario no encontrado");
        return;
    }

    private void invitarGato(String usuario) throws IOException {
        UnCliente destino = ServidorMulti.clientes.get(usuario);
        if (destino != null) {
            cliente.salida().writeUTF("enviaste invitacion a : " + destino.getId());
            InvitacionGato x = new InvitacionGato(cliente.getId(), destino.getId());
            destino.salida().writeUTF("recibiste una invitacion (jugar gato) de ->" + cliente.getId() + " /ga {usr} -> para aceptar invitacion");
            return;
        }
        cliente.salida().writeUTF("usuario no encontrado");
        return;
    }

    private String bloquearUsuario(String mensaje) {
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

    private String listarBloqueados() {
        List<Bloqueo> lista = new BloqueoDao().listarBloqueados(new Bloqueo(cliente.getId(), ""));
        StringBuilder bloqueados = new StringBuilder();
        for (Bloqueo b : lista) {
            bloqueados.append(b.getPablo() + "\n");
        }
        return bloqueados.toString();
    }

    private String desbloquearUsuario(String mensaje) {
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

    private void enviarUMcast(String mensaje) throws IOException {//verificar si existe usr
        String quienes = getQuienes(mensaje);
        UnCliente destino;
        if (quienes.contains(",")) {//multicast
            String[] partes = quienes.split(",");
            for (String quien : partes) {
                destino = ServidorMulti.clientes.get(quien);
                destino.salida().writeUTF(cliente.getId() + "-> " + mensaje);
            }

        }
        destino = ServidorMulti.clientes.get(quienes);
        destino.salida().writeUTF(cliente.getId() + "-> " + mensaje);
    }

    private void enviarBroadcast(String mensaje) throws IOException {
        for (UnCliente c : ServidorMulti.clientes.values()) {
            if (!c.getId().equals(cliente.getId())) {
                //excepto gente bloqueada
                if (!new BloqueoDao().comuniacionBloqueada(new Bloqueo(cliente.getId(), c.getId()))) {
                    c.salida().writeUTF(cliente.getId() + "-> " + mensaje);
                }
            }
        }
    }

    private String getQuienes(String mensaje) {
        if (mensaje.startsWith("@")) {
            return mensaje.replace("@", "");
        }
        return mensaje;
    }
}
