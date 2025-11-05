package Servicio;

import Datos.GatoDao;
import Dominio.Gato;
import java.io.IOException;
import servidorasincrono.ServidorMulti.UnCliente;

public class jugarGato {

    private static final char VACIO = ' ';
    private static final char[][] tablero = new char[3][3];

    private final UnCliente pedro;
    private final UnCliente pablo;
    public UnCliente jugadorActual;

    public jugarGato(UnCliente pedro, UnCliente pablo) throws IOException {
        this.pedro = pedro;
        this.pablo = pablo;
        jugadorActual = pedro; // random
        inicializarTablero();
        enviarATodos("=== NUEVO JUEGO ENTRE " + pedro.getId() + " y " + pablo.getId() + " ===");
        enviarATodos(imprimirTablero());
        iniciarPartida();
    }

    public void iniciarPartida() throws IOException {
        while (true) {
            UnCliente rival = (jugadorActual == pedro) ? pablo : pedro;
            char simbolo = (jugadorActual == pedro) ? 'X' : 'O';
            jugadorActual.salida().writeUTF("Tu turno, " + jugadorActual.getId() + ". Eres '" + simbolo + "'");
            jugadorActual.salida().writeUTF("Esperando a que " + rival.getId() + " termine su turno");
            boolean valido = false;
            while (!valido) {
                int fila = 0;
                int columna = 0;
                try {
                    jugadorActual.salida().writeUTF("Ingresa fila (1-3): ");
                    fila = Integer.parseInt(jugadorActual.entrada().readUTF()) - 1;
                    jugadorActual.salida().writeUTF("Ingresa columna (1-3): ");
                    columna = Integer.parseInt(jugadorActual.entrada().readUTF()) - 1;

                } catch (Exception e) {
                    jugadorActual.salida().writeUTF("dato no valido");
                }
                if (movimientoValido(fila, columna)) {
                    tablero[fila][columna] = simbolo;
                    valido = true;
                } else {
                    jugadorActual.salida().writeUTF("Movimiento inválido, intenta de nuevo.");
                }
            }

            enviarATodos(imprimirTablero());

            if (hayGanador(simbolo)) {
                enviarATodos("Jugador " + jugadorActual.getId() + " (" + simbolo + ") ha ganado!");
                pedro.asignarEstaJugando(false);
                pablo.asignarEstaJugando(false);
                new GatoDao().insertar(new Gato(pedro.getId(), pablo.getId(), jugadorActual.getId(),rival.getId()));
                break;
            }

            if (tableroLleno()) {
                enviarATodos("¡Empate!");
                new GatoDao().insertar(new Gato(pedro.getId(), pablo.getId(), "empate","empate"));
                break;
            }

            // Cambiar turno
            jugadorActual = rival;
        }

    }

    private void inicializarTablero() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                tablero[i][j] = VACIO;
            }
        }
    }

    private boolean movimientoValido(int fila, int columna) {
        return fila >= 0 && fila < 3 && columna >= 0 && columna < 3 && tablero[fila][columna] == VACIO;
    }

    private boolean tableroLleno() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (tablero[i][j] == VACIO) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean hayGanador(char simbolo) {
        for (int i = 0; i < 3; i++) {
            if (tablero[i][0] == simbolo && tablero[i][1] == simbolo && tablero[i][2] == simbolo) {
                return true;
            }
            if (tablero[0][i] == simbolo && tablero[1][i] == simbolo && tablero[2][i] == simbolo) {
                return true;
            }
        }
        if (tablero[0][0] == simbolo && tablero[1][1] == simbolo && tablero[2][2] == simbolo) {
            return true;
        }
        if (tablero[0][2] == simbolo && tablero[1][1] == simbolo && tablero[2][0] == simbolo) {
            return true;
        }
        return false;
    }

    private String imprimirTablero() {
        StringBuilder sb = new StringBuilder("\n  1   2   3\n");
        for (int i = 0; i < 3; i++) {
            sb.append((i + 1)).append(" ");
            for (int j = 0; j < 3; j++) {
                sb.append(tablero[i][j]);
                if (j < 2) {
                    sb.append(" | ");
                }
            }
            sb.append("\n");
            if (i < 2) {
                sb.append(" ---+---+---\n");
            }
        }
        return sb.toString();
    }

    private void enviarATodos(String mensaje) throws IOException {
        pedro.salida().writeUTF(mensaje);
        pablo.salida().writeUTF(mensaje);
    }
}
