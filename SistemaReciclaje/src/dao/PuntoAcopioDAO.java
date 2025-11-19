package dao;

import conexion.ConexionBD;
import modelo.PuntoAcopio;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PuntoAcopioDAO {

    // Insertar nuevo punto de acopio
    public boolean insertar(PuntoAcopio p) {
        String sql = "INSERT INTO punto_acopio(nombre, direccion, distrito) VALUES (?, ?, ?)";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getDireccion());
            ps.setString(3, p.getDistrito());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.err.println("Error insertar punto_acopio: " + e.getMessage());
            return false;
        }
    }

    // Actualizar punto de acopio existente
    public boolean actualizar(PuntoAcopio p) {
        String sql = "UPDATE punto_acopio SET nombre=?, direccion=?, distrito=? WHERE id=?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getDireccion());
            ps.setString(3, p.getDistrito());
            ps.setInt(4, p.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.err.println("Error actualizar punto_acopio: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM punto_acopio WHERE id=?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            // Solo logueamos, no usamos JOptionPane aquí
            System.err.println("Error eliminar punto_acopio: " + e.getMessage());
            return false;
        }
    }


    // Obtener punto de acopio por ID
    public PuntoAcopio obtenerPorId(int id) {
        String sql = "SELECT * FROM punto_acopio WHERE id=?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new PuntoAcopio(
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getString("direccion"),
                            rs.getString("distrito")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error obtener punto_acopio: " + e.getMessage());
        }
        return null;
    }

    // Listar todos los puntos de acopio
    public List<PuntoAcopio> listar() {
        List<PuntoAcopio> lista = new ArrayList<>();
        String sql = "SELECT * FROM punto_acopio ORDER BY id DESC";
        try (Connection con = ConexionBD.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new PuntoAcopio(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("direccion"),
                        rs.getString("distrito")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error listar punto_acopio: " + e.getMessage());
        }
        return lista;
    }

    // Verificar duplicidad al insertar
    public boolean existePuntoInsertar(PuntoAcopio p) {
        String sql = "SELECT * FROM punto_acopio WHERE nombre=? OR direccion=? OR distrito=?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getDireccion());
            ps.setString(3, p.getDistrito());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("Error verificar duplicidad (insertar): " + e.getMessage());
            return true; // por seguridad, asumimos duplicado si hay error
        }
    }

    // Verificar duplicidad al actualizar (excluyendo el mismo ID)
    public boolean existePuntoActualizar(PuntoAcopio p) {
        String sql = "SELECT * FROM punto_acopio WHERE (nombre=? OR direccion=? OR distrito=?) AND id<>?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getDireccion());
            ps.setString(3, p.getDistrito());
            ps.setInt(4, p.getId());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("Error verificar duplicidad (actualizar): " + e.getMessage());
            return true;
        }
    }
}
