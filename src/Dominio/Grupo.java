package Dominio;

import java.util.List;
import servidorasincrono.ServidorMulti.UnCliente;

public class Grupo {

    private String nombre;
    private String creador;
    private List<UnCliente> miembros;
    

    public Grupo(String nombre, String creador) {
        this.nombre = nombre;
        this.creador = creador;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
     public String getCreador() {
        return creador;
    }

    public void setCreador(String creador) {
        this.creador = creador;
    }

    public List<UnCliente> getMiembros() {
        return miembros;
    }

    public void setMiembros(List<UnCliente> miembros) {
        this.miembros = miembros;
    }

    @Override
    public String toString() {
        return "Nombre: " + nombre + " Creador: "+creador+ " Miembros: " + miembros+"\n";
    }

}
