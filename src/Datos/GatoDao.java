package Datos;

import Dominio.Gato;
import Dominio.Usuario;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import servidorasincrono.ServidorMulti.UnCliente;

public class GatoDao {

    private static final String SQL_SELECT = "SELECT pedro, pablo, ganador FROM gato";
    private static final String SQL_INSERT = "INSERT INTO gato(pedro, pablo, ganador) VALUES (?, ?, ?)";
    private static final String SQL_UPDATE = "UPDATE usuario SET password = ? WHERE username = ?";
    private static final String SQL_DELETE = "DELETE FROM usuario WHERE username = ?";
    List<Gato> gatos;

  
    
    public List<Map.Entry<String, Integer>> obtenerRanking() {
    // Mapa para contar victorias por jugador
    HashMap<String, Integer> ranking = new HashMap<>();

    // Recorremos todas las partidas
    for (Gato partida : listar()) {
        String ganador = partida.getGanador();

        // Si hay ganador (por si hay empates o nulos)
        if (ganador != null && !ganador.isEmpty()) {
            ranking.put(ganador, ranking.getOrDefault(ganador, 0) + 1);
        }
    }

    // Convertimos el mapa en una lista de entradas (jugador, victorias)
    List<Map.Entry<String, Integer>> listaRanking = new ArrayList<>(ranking.entrySet());

    // Ordenamos la lista de mayor a menor por cantidad de victorias
    listaRanking.sort((a, b) -> b.getValue().compareTo(a.getValue()));

    return listaRanking;
}

    
    // Obtener todos los usuarios
    public List<Gato> listar() {
        gatos = new ArrayList<>();
        try (Connection conn = Conexion.getConnection(); PreparedStatement stmt = conn.prepareStatement(SQL_SELECT); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                String pedro = rs.getString("pedro");
                String pablo = rs.getString("pablo");
                String ganador = rs.getString("ganador");
                gatos.add(new Gato(pedro, pablo, ganador));
            }

        } catch (SQLException e) {
            e.printStackTrace(System.out);
        }
        return gatos;
    }

    // Insertar nuevo usuario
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

    // Actualizar contraseña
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
