package Datos;

import Dominio.Gato;
import Dominio.Usuario;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GatoDao {

    private static final String SQL_SELECT = "SELECT pedro, pablo, ganador FROM gato";
    private static final String SQL_INSERT = "INSERT INTO gato(pedro, pablo, ganador) VALUES (?, ?, ?)";
    private static final String SQL_UPDATE = "UPDATE usuario SET password = ? WHERE username = ?";
    private static final String SQL_DELETE = "DELETE FROM usuario WHERE username = ?";
    List<Gato> gatos;

  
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
