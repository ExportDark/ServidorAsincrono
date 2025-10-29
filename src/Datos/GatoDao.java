package Datos;

import Dominio.Gato;
import Dominio.GatoRanking;
import Dominio.Usuario;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import servidorasincrono.ServidorMulti.UnCliente;

public class GatoDao {

    private static final String SQL_SELECT = "SELECT pedro, pablo, ganador, perdedor FROM gato";
    private static final String SQL_INSERT = "INSERT INTO gato(pedro, pablo, ganador) VALUES (?, ?, ?)";
    private static final String SQL_UPDATE = "UPDATE usuario SET password = ? WHERE username = ?";
    private static final String SQL_DELETE = "DELETE FROM usuario WHERE username = ?";
    List<Gato> gatos;

    public List<GatoRanking> gatoRanking() {
        List<Gato> lista = listar();
        List<GatoRanking> ranking = new ArrayList<>();

        for (Gato partida : lista) {
            String ganador = partida.getGanador();
            GatoRanking grGanador = buscarJugador(ranking, ganador);
            if (grGanador == null) {
                grGanador = new GatoRanking(ganador, 0, 0, 0);
                ranking.add(grGanador);
            }
            grGanador.setGanadas(grGanador.getGanadas() + 1);
        }

        for (Gato partida : lista) {
            String perdedor = partida.getPerdedor();
            if (perdedor != null && !perdedor.isEmpty()) {
                GatoRanking grPerdedor = buscarJugador(ranking, perdedor);
                if (grPerdedor == null) {
                    grPerdedor = new GatoRanking(perdedor, 0, 0, 0);
                    ranking.add(grPerdedor);
                }
                grPerdedor.setPerdidas(grPerdedor.getPerdidas() + 1);
            }
        }

        for (GatoRanking gr : ranking) {
            int ganadas = gr.getGanadas();
            int perdidas = gr.getPerdidas();
            float winrate = (perdidas > 0) ? (ganadas * 100 / (ganadas + perdidas)) : 100;
            gr.setWinrate(winrate);
        }

        ranking.sort((a, b) -> Integer.compare(b.getGanadas(), a.getGanadas()));

        return ranking;
    }

    private GatoRanking buscarJugador(List<GatoRanking> lista, String nombre) {
        for (GatoRanking gr : lista) {
            if (gr.getJugadorsito().equalsIgnoreCase(nombre)) { // <-- usa equalsIgnoreCase
                return gr;
            }
        }
        return null;
    }
    public String compararWinrate(String cliente,String usuario){
        GatoRanking jugador1 = buscarJugador(gatoRanking(), cliente);
        GatoRanking jugador2 = buscarJugador(gatoRanking(), usuario);
        return cliente+" "+jugador1.getWinrate() +"% "+usuario+jugador2.getWinrate()+"%";
    }
    public List<Gato> listar() {
        gatos = new ArrayList<>();
        try (Connection conn = Conexion.getConnection(); PreparedStatement stmt = conn.prepareStatement(SQL_SELECT); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                String pedro = rs.getString("pedro");
                String pablo = rs.getString("pablo");
                String ganador = rs.getString("ganador");
                String perdedor = rs.getString("perdedor");
                gatos.add(new Gato(pedro, pablo, ganador,perdedor));
            }

        } catch (SQLException e) {
            e.printStackTrace(System.out);
        }
        return gatos;
    }

    public int insertar(Gato gato) {
        int registros = 0;
        try (Connection conn = Conexion.getConnection(); PreparedStatement stmt = conn.prepareStatement(SQL_INSERT)) {

            stmt.setString(1, gato.getPedro());
            stmt.setString(2, gato.getPablo());
            stmt.setString(3, gato.getGanador());
            registros = stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace(System.out);
        }
        return registros;
    }

    public int actualizar(Usuario usuario) {
        int registros = 0;
        try (Connection conn = Conexion.getConnection(); PreparedStatement stmt = conn.prepareStatement(SQL_UPDATE)) {

            stmt.setString(1, usuario.getPassword());
            stmt.setString(2, usuario.getUsername());
            registros = stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace(System.out);
        }
        return registros;
    }

    // reset ranking
//    public int eliminar(arreglar error aqui) {
//        int registros = 0;
//        try (Connection conn = Conexion.getConnection(); PreparedStatement stmt = conn.prepareStatement(SQL_DELETE)) {
//
//            stmt.setString(1, usuario.getUsername());
//            registros = stmt.executeUpdate();
//
//        } catch (SQLException e) {
//            e.printStackTrace(System.out);
//        }
//        return registros;
//    }
}
