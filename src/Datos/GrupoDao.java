package Datos;

import Dominio.Grupo;
import Dominio.MensajeGrupo;
import Dominio.Usuario;
import Dominio.UsuarioGrupo;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GrupoDao {

    private static final String SQL_SELECT_G = "SELECT nombre, creador FROM grupo";
    private static final String SQL_INSERT_G = "INSERT INTO grupo(nombre, creador) VALUES (?, ?)";
    private static final String SQL_UPDATE_G = "UPDATE grupo SET nombre = ? WHERE nombre = ?";
    private static final String SQL_DELETE_G = "DELETE FROM grupo WHERE nombre = ?";

    private static final String SQL_SELECT_UG = "SELECT usuario, grupo FROM usuariogrupo";
    private static final String SQL_INSERT_UG = "INSERT INTO usuariogrupo(usuario, grupo) VALUES (?, ?)";
    private static final String SQL_DELETE_UG = "DELETE FROM usuariogrupo WHERE  usuario = ? and grupo = ?";

    private static final String SQL_SELECT_MG = "SELECT usuario, grupo, mensaje FROM mensajegrupo";
    private static final String SQL_INSERT_MG = "INSERT INTO mensajegrupo(usuario,grupo,mensaje) VALUES (?, ?, ?)";
    List<Grupo> grupos;
    List<Usuario> usuarios;

    public List<Grupo> listarGrupos() {//mostrar todos los grupos (nombre, creador)
        grupos = new ArrayList<>();
        try (Connection conn = Conexion.getConnection(); PreparedStatement stmt = conn.prepareStatement(SQL_SELECT_G); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                String nombre = rs.getString("nombre");
                String creador = rs.getString("creador");
                grupos.add(new Grupo(nombre, creador));
            }

        } catch (SQLException e) {
            e.printStackTrace(System.out);
        }
        return grupos;
    }

    public int insertarGrupo(Grupo grupo) {//insertar un nuevo grupo
        int registros = 0;
        try (Connection conn = Conexion.getConnection(); PreparedStatement pstm = conn.prepareStatement(SQL_INSERT_G)) {

            pstm.setString(1, grupo.getNombre());
            pstm.setString(2, grupo.getCreador());
            registros = pstm.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace(System.out);
        }
        return registros;
    }

    public int actualizarGrupo(Grupo grupo, String nuevoNombre) {
        int registros = 0;
        try (Connection conn = Conexion.getConnection(); PreparedStatement stmt = conn.prepareStatement(SQL_UPDATE_G)) {

            stmt.setString(1, nuevoNombre);
            stmt.setString(2, grupo.getNombre());
            registros = stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace(System.out);
        }
        return registros;
    }

    public int eliminarGrupo(String nombre) {
        int registros = 0;
        try (Connection conn = Conexion.getConnection(); PreparedStatement stmt = conn.prepareStatement(SQL_DELETE_G)) {

            stmt.setString(1, nombre);
            registros = stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace(System.out);
        }
        return registros;
    }

    public List<String> listarMisGrupos(String usuario) {//mostrar que grupos pertenece un usuario
        List<String> lista = new ArrayList();
        try (Connection conn = Conexion.getConnection(); PreparedStatement stmt = conn.prepareStatement(SQL_SELECT_UG); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                if (rs.getString("usuario").equals(usuario)) {
                    lista.add(rs.getString("grupo"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace(System.out);
        }
        return lista;
    }

    public List<Usuario> listarUsuariosGrupo(Grupo grupo) {//mostrar los usuarios que pertenecen a un grupo
        usuarios = new ArrayList<>();
        try (Connection conn = Conexion.getConnection(); PreparedStatement stmt = conn.prepareStatement(SQL_SELECT_UG); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                String usuario = rs.getString("usuario");
                if (rs.getString("grupo").equals(grupo.getNombre())) {
                    usuarios.add(new Usuario(usuario));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace(System.out);
        }
        return usuarios;
    }

    public Grupo insertarMiembros(Grupo grupo) {
        List<Usuario> lista = listarUsuariosGrupo(grupo);
        grupo.setMiembros(lista);
        return grupo;
    }

    public Grupo obtenerGrupo(String nombre) {
        for (Grupo x : listarGrupos()) {
            if (x.getNombre().equals(nombre)) {
                return insertarMiembros(x);
            }
        }
        return null;
    }

    public boolean existeGrupo(String grupo) {
        for (Grupo x : listarGrupos()) {
            if (x.getNombre().equals(grupo)) {
                return true;
            }
        }
        return false;
    }

    public int insertarUsuarioGrupo(String usuario, Grupo grupo) {
        int registros = 0;
        try (Connection conn = Conexion.getConnection(); PreparedStatement pstm = conn.prepareStatement(SQL_INSERT_UG)) {
            pstm.setString(1, usuario);
            pstm.setString(2, grupo.getNombre());
            registros = pstm.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace(System.out);
        }
        return registros;
    }

    public int actualizarUsuarioGrupo(Grupo grupo, String nuevoNombre) {
        int registros = 0;
        try (Connection conn = Conexion.getConnection(); PreparedStatement stmt = conn.prepareStatement(SQL_UPDATE_G)) {

            stmt.setString(1, nuevoNombre);
            stmt.setString(2, grupo.getNombre());
            registros = stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace(System.out);
        }
        return registros;
    }

    public int eliminarUsuarioGrupo(String usuario, Grupo grupo) {
        int registros = 0;
        try (Connection conn = Conexion.getConnection(); PreparedStatement stmt = conn.prepareStatement(SQL_DELETE_UG)) {

            stmt.setString(1, usuario);
            stmt.setString(1, grupo.getNombre());
            registros = stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace(System.out);
        }
        return registros;
    }

    public boolean insertarMensajeGrupo(String id, String grupo, String mensaje) {
        try (Connection conn = Conexion.getConnection(); PreparedStatement pstm = conn.prepareStatement(SQL_INSERT_MG)) {
            pstm.setString(1, id);
            pstm.setString(2, grupo);
            pstm.setString(3, mensaje);
            pstm.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace(System.out);
        }return false;
    }

    public List<MensajeGrupo> listarMensajesGrupo(String grupo) {
        List<MensajeGrupo> lista = new ArrayList<>();
        try (Connection conn = Conexion.getConnection(); PreparedStatement stmt = conn.prepareStatement(SQL_SELECT_MG); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                if (grupo.equals(rs.getString("grupo"))) {
                    String usuario = rs.getString("usuario");
                    String mensaje = rs.getString("mensaje");
                    lista.add(new MensajeGrupo(usuario, grupo, mensaje));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace(System.out);
        }
        return lista;
    }
}
