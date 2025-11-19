package dao;

import conexion.ConexionBD;
import modelo.Usuario;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    // Insertar nuevo usuario
    public boolean insertar(Usuario u) {
        String sql = "INSERT INTO usuario(nombre, email, dni, puntos_acumulados) VALUES (?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getDni());
            ps.setInt(4, u.getPuntosAcumulados());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.err.println("Error insertar usuario: " + e.getMessage());
            return false;
        }
    }

    // Actualizar usuario existente
    public boolean actualizar(Usuario u) {
        String sql = "UPDATE usuario SET nombre=?, email=?, dni=?, puntos_acumulados=? WHERE id=?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getDni());
            ps.setInt(4, u.getPuntosAcumulados());
            ps.setInt(5, u.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.err.println("Error actualizar usuario: " + e.getMessage());
            return false;
        }
    }

    // Eliminar usuario por ID
    public boolean eliminar(int id) {
        String sql = "DELETE FROM usuario WHERE id=?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.err.println("Error eliminar usuario: " + e.getMessage());
            return false;
        }
    }

    // Listar todos los usuarios
    public List<Usuario> listar() {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuario ORDER BY id DESC";
        try (Connection con = ConexionBD.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Usuario(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("email"),
                        rs.getString("dni"),
                        rs.getInt("puntos_acumulados")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error listar usuarios: " + e.getMessage());
        }
        return lista;
    }

    // Obtener usuario por ID
    public Usuario obtenerPorId(int id) {
        String sql = "SELECT * FROM usuario WHERE id=?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Usuario(
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getString("email"),
                            rs.getString("dni"),
                            rs.getInt("puntos_acumulados")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error obtener usuario: " + e.getMessage());
        }
        return null;
    }

    // Verificar duplicidad para INSERTAR
    public boolean existeUsuarioInsertar(Usuario u) {
        String sql = "SELECT * FROM usuario WHERE nombre=? OR email=? OR dni=?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getDni());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("Error verificar duplicidad (insertar): " + e.getMessage());
            return true;
        }
    }

    // Verificar duplicidad para ACTUALIZAR (excluyendo el mismo ID)
    public boolean existeUsuarioActualizar(Usuario u) {
        String sql = "SELECT * FROM usuario WHERE (nombre=? OR email=? OR dni=?) AND id<>?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getDni());
            ps.setInt(4, u.getId());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("Error verificar duplicidad (actualizar): " + e.getMessage());
            return true;
        }
    }
}
