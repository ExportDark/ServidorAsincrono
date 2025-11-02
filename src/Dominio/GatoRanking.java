package Dominio;
public class GatoRanking {
    private String jugadorsito;
    private int ganadas;
    private int perdidas;
    private int empates;
    private float winrate;
    private int puntos;
    public GatoRanking() {
    }

    public GatoRanking(String jugadorsito, int ganadas, int perdidas, int empates, float winrate) {
        this.jugadorsito = jugadorsito;
        this.ganadas = ganadas;
        this.perdidas = perdidas;
        this.winrate = winrate;
        this.empates = empates;
    }

    public String getJugadorsito() {
        return jugadorsito;
    }

    public void setJugadorsito(String jugadorsito) {
        this.jugadorsito = jugadorsito;
    }

    public int getGanadas() {
        return ganadas;
    }

    public void setGanadas(int ganadas) {
        this.ganadas = ganadas;
    }

    public int getPerdidas() {
        return perdidas;
    }

    public void setPerdidas(int perdidas) {
        this.perdidas = perdidas;
    }

    public float getWinrate() {
        return winrate;
    }

    public void setWinrate(float winrate) {
        this.winrate = winrate;
    }

    public int getEmpates() {
        return empates;
    }

    public void setEmpates(int empates) {
        this.empates = empates;
    }
    public int getPuntos(){
        return ganadas*2+empates;
    }

    @Override
    public String toString() {
        return jugadorsito+" Ganadas: "+ ganadas +" Perdidas: " + perdidas + " Empates: " + empates +" Puntos Totales: "+getPuntos()+" Winrate:  " + winrate +"\n";
    }

    
}
