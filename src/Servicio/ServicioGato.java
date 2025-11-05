package Servicio;

import Datos.GatoDao;
import Dominio.GatoRanking;
import Dominio.InvitacionGato;
import java.io.IOException;
import java.util.List;
import servidorasincrono.ServidorMulti.ServidorMulti;
import servidorasincrono.ServidorMulti.UnCliente;

public class ServicioGato {

    private UnCliente cliente;
    private GatoDao gd = new GatoDao();

    public ServicioGato(UnCliente cliente) {
        this.cliente = cliente;
    }

    public String invitarGato(String usuario) throws IOException {
        UnCliente destino = ServidorMulti.clientes.get(usuario.split(" ")[1]);
        if (destino != null) {
            InvitacionGato x = new InvitacionGato(cliente.getId(), destino.getId());
            destino.salida().writeUTF("recibiste una invitacion (jugar gato) de -> " + cliente.getId() + " /aceptargato {usuario} -> para aceptar invitacion");
            return "solicitud enviada -> " + destino.getId();
        }
        return "usuario no encontrado";
    }

    public List<GatoRanking> gatoRanking() {
        return gd.gatoRanking();
    }
    public String compararRanking(String pedro, String pablo){
        return gd.compararWinrate(pedro, pablo);
    }
    public String aceptarGato(String usuario) throws IOException {
        UnCliente invitador = ServidorMulti.clientes.get(usuario.split(" ")[1]);
        if (invitador != null) {
            List<InvitacionGato> li = new InvitacionGato().getListaInvitaciones();
            for (InvitacionGato ig : li) {
                if (ig.getPedro().equals(invitador.getId()) && ig.getPablo().equals(cliente.getId())) {
                    invitador.salida().writeUTF("invitacion aceptada :" + cliente.getId());
                    cliente.asignarEstaJugando(true);
                    invitador.asignarEstaJugando(true);
                    new jugarGato(invitador, cliente);
                    return "comienza la partida...";
                }
            }
            return "sin invitaciones pendientes";
        }

        return "usuario no encontrado";
    }
}
