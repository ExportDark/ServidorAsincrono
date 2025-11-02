package Dominio;
public class UsuarioGrupo {
private String usuario;
private String grupo;

    public UsuarioGrupo(String usuario, String grupo) {
        this.usuario = usuario;
        this.grupo = grupo;
    }

    public void setGrupo(String grupo) {
        this.grupo = grupo;
    }

    public String getGrupo() {
        return grupo;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    @Override
    public String toString() {
        return  "Grupo: " + grupo + "\n";
    }


}
