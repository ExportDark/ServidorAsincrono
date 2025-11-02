package Datos;

import Dominio.Grupo;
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
    List<Grupo> grupos;
    List<Usuario> usuarios;
    List<UsuarioGrupo> usuariogrupo;
    
    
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


    public int actualizarGrupo(Grupo grupo,String nuevoNombre) {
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

    public int eliminarGrupo(Grupo grupo) {
        int registros = 0;
        try (Connection conn = Conexion.getConnection(); PreparedStatement stmt = conn.prepareStatement(SQL_DELETE_G)) {

            stmt.setString(1, grupo.getNombre());
            registros = stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace(System.out);
        }
        return registros;
    }
    
    public List<UsuarioGrupo> listarUsuariosGrupo(Usuario usuario) {//mostrar que grupos pertenece un usuario
        usuariogrupo = new ArrayList<>();
        try (Connection conn = Conexion.getConnection(); PreparedStatement stmt = conn.prepareStatement(SQL_SELECT_UG); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                if (rs.getString("usuario").equals(usuario.getUsername())) {
                usuariogrupo.add(new UsuarioGrupo(usuario.getUsername(),rs.getString("grupo")));    
                }
            }
        } catch (SQLException e) {
            e.printStackTrace(System.out);
        }
        return usuariogrupo;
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
    public Grupo insertarMiembros(Grupo grupo){
        List<Usuario> lista = listarUsuariosGrupo(grupo);
        grupo.setMiembros(lista);
        return grupo;
    }
    public Grupo obtenerGrupo(String nombre){
        for(Grupo x : listarGrupos()){
            if (x.getNombre().equals(nombre)) {
                return insertarMiembros(x);
            }
        }
        return null;
    }
    public boolean existeGrupo(String grupo){
        for(Grupo x : listarGrupos()){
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


    public int actualizarUsuarioGrupo(Grupo grupo,String nuevoNombre) {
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

    public int eliminarUsuarioGrupo(Usuario usuario, Grupo grupo) {
        int registros = 0;
        try (Connection conn = Conexion.getConnection(); PreparedStatement stmt = conn.prepareStatement(SQL_DELETE_UG)) {

            stmt.setString(1, usuario.getUsername());
            stmt.setString(1, grupo.getNombre());
            registros = stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace(System.out);
        }
        return registros;
    }
}

