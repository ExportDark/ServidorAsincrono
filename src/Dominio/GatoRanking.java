package Dominio;
public class GatoRanking {
    private String jugadorsito;
    private int ganadas;
    private int perdidas;
    private float winrate;

    public GatoRanking() {
    }

    public GatoRanking(String jugadorsito, int ganadas, int perdidas, float winrate) {
        this.jugadorsito = jugadorsito;
        this.ganadas = ganadas;
        this.perdidas = perdidas;
        this.winrate = winrate;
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

    @Override
    public String toString() {
        return "GatoRanking{" + "jugadorsito=" + jugadorsito + ", ganadas=" + ganadas + ", perdidas=" + perdidas + ", winrate=" + winrate + '}'+"\n";
    }
    
}
