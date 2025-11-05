package Servicio;

import Datos.BloqueoDao;
import Dominio.Bloqueo;
import java.io.IOException;
import servidorasincrono.ServidorMulti.ServidorMulti;
import servidorasincrono.ServidorMulti.UnCliente;

public class Mensaje {

    private final UnCliente cliente;
    private final Sesion sesion;
    ServicioUsuarios sUsuario;
    ServicioGato sGato;
    ServicioGrupo sGrupo;

    public Mensaje(UnCliente cliente, Sesion sesion) {
        this.cliente = cliente;
        this.sesion = sesion;
        sUsuario = new ServicioUsuarios(cliente);
        sGato = new ServicioGato(cliente);
        sGrupo = new ServicioGrupo(cliente);
    }

    public void procesarMensaje(String mensaje) throws IOException {
        if (cliente.estaJugando()) {
            return;
        }
        cliente.salida().writeUTF("[" + cliente.getGrupo() + "]" + cliente.getId() + "-> " + mensaje);
        if (!sesion.esInvitado()) {
            String comando = mensaje.split(" ")[0];
            switch (comando) {
                case "/help":
                    cliente.salida().writeUTF(sesion.getComandos());
                    break;
                case "@":
                    enviarUMcast(mensaje);
                    sesion.consumirMensaje();
                    break;
                case "/agregar":
                    cliente.salida().writeUTF(sUsuario.agregarAmigo(mensaje));
                    break;
                case "/eliminar":
                    cliente.salida().writeUTF(sUsuario.agregarAmigo(mensaje));
                    break;
                case "/grupo":
                    cliente.salida().writeUTF(sGrupo.grupo(mensaje));
                    break;
                case "/grupos":
                    cliente.salida().writeUTF(sGrupo.mostrarGrupos().toString());
                    break;
                case "/misgrupos":
                    cliente.salida().writeUTF(sGrupo.listarMisGrupos().toString());
                    break;
                case "/creargrupo":
                    cliente.salida().writeUTF(sGrupo.crearGrupo(mensaje));
                    break;
                case "/eliminargrupo":
                    cliente.salida().writeUTF(sGrupo.eliminarGrupo(mensaje));
                    break;
                case "/nombregrupo":
                    cliente.salida().writeUTF(sGrupo.cambiarNombreGrupo(mensaje));
                    break;
                case "/entrargrupo":
                    if (sGrupo.entrarGrupo(mensaje))cliente.salida().writeUTF(sGrupo.listarMensajesGrupo(cliente.getGrupo()));
                    break;
                case "/salirgrupo":
                    cliente.salida().writeUTF(sGrupo.salirGrupo(mensaje));
                    break;
                case "/bloquear":
                    cliente.salida().writeUTF(sUsuario.bloquearUsuario(mensaje));
                    break;
                case "/desbloquear":
                    cliente.salida().writeUTF(sUsuario.desbloquearUsuario(mensaje));
                    break;
                case "/listarbloqueados":
                    cliente.salida().writeUTF(sUsuario.listarBloqueados());
                    break;
                case "/invitargato":
                    cliente.salida().writeUTF(sGato.invitarGato(mensaje));
                    break;
                case "/aceptargato":
                    cliente.salida().writeUTF(sGato.aceptarGato(mensaje));
                    break;
                case "/gatoRanking":
                    cliente.salida().writeUTF(sGato.gatoRanking().toString());
                    break;
                case "/comparargato":
                    cliente.salida().writeUTF(sGato.compararRanking(cliente.getId(), mensaje.split(" ")[1]));
                    break;
                case "/salir":
                    sesion.cerrarSesion();
                    break;
                default:
                    enviarBroadcast(mensaje); // <- TODOS
                    sesion.consumirMensaje();
            }
            return;
        }
        if (sesion.getMensajesRestantes() <= 1) {
            cliente.salida().writeUTF("prueba agotada");
            sesion.setMenuInicio(true);
            sesion.setInvitado(true);
        }
        enviarBroadcast(mensaje); // <- TODOS
        sesion.consumirMensaje();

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
        destino.salida().writeUTF(cliente.getId() + "-> " + mensaje + "\n");
    }

    private void enviarBroadcast(String mensaje) throws IOException {
        for (UnCliente c : ServidorMulti.clientes.values()) {
            if (!c.getId().equals(cliente.getId()) && c.getGrupos().contains(cliente.getGrupo())) {
                //excepto gente bloqueada
                if (!new BloqueoDao().comuniacionBloqueada(new Bloqueo(cliente.getId(), c.getId()))) {
                    c.salida().writeUTF(sGrupo.insertarMensajeGrupo(mensaje)?"insertado":"no insertado");
                    c.salida().writeUTF("[" + cliente.getGrupo() + "]" + cliente.getId() + "-> " + mensaje);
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
