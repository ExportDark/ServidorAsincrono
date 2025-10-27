package Dominio;
public class Gato {
    private String pedro;
    private String pablo;
    private String ganador;

    public Gato() {
    }
    
    public Gato(String pedro,String pablo) {
        this.pedro=pedro;
        this.pablo=pablo;
    }

    public Gato(String pedro, String pablo, String ganador) {
        this.pedro = pedro;
        this.pablo = pablo;
        this.ganador = ganador;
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

    public String getGanador() {
        return ganador;
    }

    public void setGanador(String ganador) {
        this.ganador = ganador;
    }

    @Override
    public String toString() {
        return "Gato{" + "pedro=" + pedro + ", pablo=" + pablo + ", ganador=" + ganador + '}';
    }
    
}
