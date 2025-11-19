package dao;

import conexion.ConexionBD;
import modelo.Reciclaje;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReciclajeDAO {

    // Insertar nuevo reciclaje
    public boolean insertar(Reciclaje r) {
        String sql = "INSERT INTO reciclaje(usuario_id, punto_acopio_id, material, peso_kg, fecha) " +
                     "VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP)";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, r.getUsuarioId());
            ps.setInt(2, r.getPuntoAcopioId());
            ps.setString(3, r.getMaterial());
            ps.setDouble(4, r.getPesoKg());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.err.println("Error insertar reciclaje: " + e.getMessage());
            return false;
        }
    }

    // Actualizar reciclaje existente
    public boolean actualizar(Reciclaje r) {
        String sql = "UPDATE reciclaje SET usuario_id=?, punto_acopio_id=?, material=?, peso_kg=? WHERE id=?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, r.getUsuarioId());
            ps.setInt(2, r.getPuntoAcopioId());
            ps.setString(3, r.getMaterial());
            ps.setDouble(4, r.getPesoKg());
            ps.setInt(5, r.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.err.println("Error actualizar reciclaje: " + e.getMessage());
            return false;
        }
    }

    // Eliminar reciclaje por ID
    public boolean eliminar(int id) {
        String sql = "DELETE FROM reciclaje WHERE id=?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.err.println("Error eliminar reciclaje: " + e.getMessage());
            return false;
        }
    }

    // Obtener reciclaje por ID
    public Reciclaje obtenerPorId(int id) {
        String sql = "SELECT * FROM reciclaje WHERE id=?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Reciclaje(
                            rs.getInt("id"),
                            rs.getInt("usuario_id"),
                            rs.getInt("punto_acopio_id"),
                            rs.getString("material"),
                            rs.getDouble("peso_kg"),
                            rs.getTimestamp("fecha").toLocalDateTime()
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error obtener reciclaje: " + e.getMessage());
        }
        return null;
    }

    // Listar todos los reciclajes
    public List<Reciclaje> listar() {
        List<Reciclaje> lista = new ArrayList<>();
        String sql = "SELECT * FROM reciclaje ORDER BY fecha DESC";
        try (Connection con = ConexionBD.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Reciclaje(
                        rs.getInt("id"),
                        rs.getInt("usuario_id"),
                        rs.getInt("punto_acopio_id"),
                        rs.getString("material"),
                        rs.getDouble("peso_kg"),
                        rs.getTimestamp("fecha").toLocalDateTime()
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error listar reciclaje: " + e.getMessage());
        }
        return lista;
    }

    // Verificar duplicidad al insertar
    public boolean existeReciclajeInsertar(Reciclaje r) {
        String sql = "SELECT * FROM reciclaje WHERE usuario_id=? AND punto_acopio_id=? AND material=? AND peso_kg=?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, r.getUsuarioId());
            ps.setInt(2, r.getPuntoAcopioId());
            ps.setString(3, r.getMaterial());
            ps.setDouble(4, r.getPesoKg());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("Error verificar duplicidad (insertar): " + e.getMessage());
            return true; // por seguridad, asumimos duplicado si hay error
        }
    }

    // Verificar duplicidad al actualizar (excluyendo el mismo ID)
    public boolean existeReciclajeActualizar(Reciclaje r) {
        String sql = "SELECT * FROM reciclaje WHERE usuario_id=? AND punto_acopio_id=? AND material=? AND peso_kg=? AND id<>?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, r.getUsuarioId());
            ps.setInt(2, r.getPuntoAcopioId());
            ps.setString(3, r.getMaterial());
            ps.setDouble(4, r.getPesoKg());
            ps.setInt(5, r.getId());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("Error verificar duplicidad (actualizar): " + e.getMessage());
            return true;
        }
    }
}
