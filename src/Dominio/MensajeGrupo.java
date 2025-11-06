package Dominio;

public class MensajeGrupo {

    private String usuario;
    private String grupo;
    private String mensaje;

    public MensajeGrupo(String usuario, String grupo, String mensaje) {
        this.usuario = usuario;
        this.grupo = grupo;
        this.mensaje = mensaje;
    }

    public String getGrupo() {
        return grupo;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setGrupo(String grupo) {
        this.grupo = grupo;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getUsuario() {
        return usuario;
    }

    @Override
    public String toString() {
        return  "["+grupo+"]"+usuario+ " ->" + mensaje+"\n";
    }

}
