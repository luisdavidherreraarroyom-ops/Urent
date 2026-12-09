package com.peaceathome.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.peaceathome.conexion.Conexion;
import com.peaceathome.model.Universidad;

public class UniversidadDAO {

    /** Universidades activas, ordenadas por nombre (para el selector del registro). */
    public List<Universidad> listarActivas() {
        List<Universidad> lista = new ArrayList<>();
        String sql = "SELECT id_universidad, nombre, ciudad, dominio_correo "
                   + "FROM dbo.Universidad WHERE activa = 1 ORDER BY nombre";

        try (Connection con = Conexion.conectar()) {
            if (con == null) {
                return lista;
            }
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Universidad(
                            rs.getInt("id_universidad"),
                            rs.getString("nombre"),
                            rs.getString("ciudad"),
                            rs.getString("dominio_correo")));
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al listar las universidades.");
            e.printStackTrace();
        }

        return lista;
    }

    /** Busca una universidad activa por su id; devuelve null si no existe o está inactiva. */
    public Universidad buscarActivaPorId(int id) {
        String sql = "SELECT id_universidad, nombre, ciudad, dominio_correo "
                   + "FROM dbo.Universidad WHERE id_universidad = ? AND activa = 1";

        try (Connection con = Conexion.conectar()) {
            if (con == null) {
                return null;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return new Universidad(
                                rs.getInt("id_universidad"),
                                rs.getString("nombre"),
                                rs.getString("ciudad"),
                                rs.getString("dominio_correo"));
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar la universidad.");
            e.printStackTrace();
        }

        return null;
    }

    public int contarActivas() {
    String sql = "SELECT COUNT(*) AS total FROM dbo.Universidad WHERE activa = 1";

    try (Connection con = Conexion.conectar()) {
        if (con == null) return 0;
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("total");
            }
        }
    } catch (SQLException e) {
        System.err.println("❌ Error al contar universidades activas.");
        e.printStackTrace();
    }
    return 0;
    }


        /**
     * Lista todas las universidades (activas e inactivas) para el panel de administración.
     */
    public List<Universidad> listarTodas() {
        List<Universidad> lista = new ArrayList<>();
        String sql = "SELECT id_universidad, nombre, ciudad, dominio_correo, activa "
                   + "FROM dbo.Universidad ORDER BY nombre";

        try (Connection con = Conexion.conectar()) {
            if (con == null) return lista;
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Universidad u = new Universidad(
                            rs.getInt("id_universidad"),
                            rs.getString("nombre"),
                            rs.getString("ciudad"),
                            rs.getString("dominio_correo"));
                    u.setActiva(rs.getBoolean("activa"));
                    lista.add(u);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al listar todas las universidades.");
            e.printStackTrace();
        }
        return lista;
    }

    /**
     * Registra una nueva universidad con su dominio de correo institucional.
     */
    public boolean insertar(Universidad u) {
        String sql = "INSERT INTO dbo.Universidad (nombre, ciudad, dominio_correo, activa) "
                   + "VALUES (?, ?, ?, 1)";

        try (Connection con = Conexion.conectar()) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, u.getNombre().trim());
                ps.setString(2, u.getCiudad().trim());
                ps.setString(3, normalizarDominio(u.getDominioCorreo()));
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al insertar universidad.");
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Actualiza nombre, ciudad y dominio institucional de una universidad existente.
     */
    public boolean actualizar(Universidad u) {
        String sql = "UPDATE dbo.Universidad SET nombre = ?, ciudad = ?, dominio_correo = ? "
                   + "WHERE id_universidad = ?";

        try (Connection con = Conexion.conectar()) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, u.getNombre().trim());
                ps.setString(2, u.getCiudad().trim());
                ps.setString(3, normalizarDominio(u.getDominioCorreo()));
                ps.setInt(4, u.getIdUniversidad());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar universidad.");
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Activa o desactiva una universidad sin romper llaves foráneas de usuarios o propiedades.
     */
    public boolean actualizarEstadoActiva(int idUniversidad, boolean activa) {
        String sql = "UPDATE dbo.Universidad SET activa = ? WHERE id_universidad = ?";

        try (Connection con = Conexion.conectar()) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setBoolean(1, activa);
                ps.setInt(2, idUniversidad);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al cambiar estado de la universidad.");
            e.printStackTrace();
        }
        return false;
    }

    private String normalizarDominio(String dominio) {
        String limpio = dominio.trim().toLowerCase();
        if (limpio.startsWith("@")) {
            limpio = limpio.substring(1);
        }
        return limpio;
    }
    
}