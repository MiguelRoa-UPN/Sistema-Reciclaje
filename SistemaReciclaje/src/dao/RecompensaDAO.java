package dao;

import conexion.ConexionBD;
import modelo.Recompensa;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RecompensaDAO {

    // Insertar nueva recompensa
    public boolean insertar(Recompensa r) {
        String sql = "INSERT INTO recompensa(usuario_id, descripcion, puntos_requeridos) VALUES (?, ?, ?)";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, r.getUsuarioId());
            ps.setString(2, r.getDescripcion());
            ps.setInt(3, r.getPuntosRequeridos());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace(); // muestra error exacto en consola
            return false;
        }
    }

    // Actualizar recompensa existente
    public boolean actualizar(Recompensa r) {
        String sql = "UPDATE recompensa SET usuario_id=?, descripcion=?, puntos_requeridos=? WHERE id=?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, r.getUsuarioId());
            ps.setString(2, r.getDescripcion());
            ps.setInt(3, r.getPuntosRequeridos());
            ps.setInt(4, r.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Eliminar recompensa por ID
    public boolean eliminar(int id) {
        String sql = "DELETE FROM recompensa WHERE id=?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Obtener recompensa por ID
    public Recompensa obtenerPorId(int id) {
        String sql = "SELECT * FROM recompensa WHERE id=?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Recompensa(
                            rs.getInt("id"),
                            rs.getInt("usuario_id"),
                            rs.getString("descripcion"),
                            rs.getInt("puntos_requeridos")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Listar todas las recompensas
    public List<Recompensa> listar() {
        List<Recompensa> lista = new ArrayList<>();
        String sql = "SELECT * FROM recompensa ORDER BY id DESC";
        try (Connection con = ConexionBD.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Recompensa(
                        rs.getInt("id"),
                        rs.getInt("usuario_id"),
                        rs.getString("descripcion"),
                        rs.getInt("puntos_requeridos")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    // Verificar duplicidad al insertar (usuario ya tiene recompensa)
    public boolean existeRecompensaInsertar(Recompensa r) {
        String sql = "SELECT * FROM recompensa WHERE usuario_id=?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, r.getUsuarioId());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return true; // por seguridad, asumimos duplicado si hay error
        }
    }

    // Verificar duplicidad al actualizar (excluyendo el mismo ID)
    public boolean existeRecompensaActualizar(Recompensa r) {
        String sql = "SELECT * FROM recompensa WHERE usuario_id=? AND id<>?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, r.getUsuarioId());
            ps.setInt(2, r.getId());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return true;
        }
    }
}
