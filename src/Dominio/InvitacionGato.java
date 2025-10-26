package Dominio;

import java.util.ArrayList;
import java.util.List;

public class InvitacionGato {
private String pedro;
private String pablo;
private static List<InvitacionGato> listaInvitaciones = new ArrayList();
    public InvitacionGato(String pedro, String pablo) {
        this.pedro = pedro;
        this.pablo = pablo;
        listaInvitaciones.add(this);
    }

    public InvitacionGato() {
    }
    
    public List<InvitacionGato> getListaInvitaciones(){
        return this.listaInvitaciones;
    }
    public String getPedro() {
        return pedro;
    }

    public void setPedro(String pedro) {
        this.pedro = pedro;
    }

    public String getPablo() {
        return pablo;
    }

    public void setPablo(String pablo) {
        this.pablo = pablo;
    }

    @Override
    public String toString() {
        return "InvitacionGato{" + "pedro=" + pedro + ", pablo=" + pablo + '}';
    }

}
