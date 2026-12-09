package com.peaceathome.data;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.peaceathome.conexion.Conexion;
import com.peaceathome.model.Propiedad;

public class PropiedadDAO {

    private Propiedad mapearPropiedad(ResultSet rs) throws SQLException {
        Propiedad p = new Propiedad();
        p.setIdPropiedad(rs.getInt("id_propiedad"));
        p.setIdAgente(rs.getInt("id_agente"));
        int idUni = rs.getInt("id_universidad");
        p.setIdUniversidad(rs.wasNull() ? null : idUni);
        p.setNombreUniversidad(rs.getString("nombre_universidad"));
        p.setDireccion(rs.getString("direccion"));
        p.setPrecio(rs.getBigDecimal("precio"));
        p.setEstado(rs.getString("estado"));
        p.setDescripcion(rs.getString("descripcion"));
        p.setTipo(rs.getString("tipo"));
        return p;
    }

    /**
     * Busca el id_agente asociado al id_usuario de la sesión del vendedor.
     * @return id_agente si existe, o -1 si no se encuentra o falla la conexión.
     */
    public int obtenerIdAgentePorUsuario(int idUsuario) {
        String sql = "SELECT id_agente FROM dbo.Agente WHERE id_usuario = ?";

        try (Connection con = Conexion.conectar()) {
            if (con == null) return -1;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, idUsuario);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt("id_agente");
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al obtener id_agente por usuario.");
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * Inserta un nuevo alojamiento en la base de datos.
     * @return true si se insertó correctamente, false en caso contrario.
     */
    public boolean insertar(Propiedad p) {
        String sql = "INSERT INTO dbo.Propiedad (id_agente, id_universidad, direccion, precio, estado, descripcion, tipo) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = Conexion.conectar()) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, p.getIdAgente());
                if (p.getIdUniversidad() != null) {
                    ps.setInt(2, p.getIdUniversidad());
                } else {
                    ps.setNull(2, Types.INTEGER);
                }
                ps.setString(3, p.getDireccion());
                ps.setBigDecimal(4, p.getPrecio());
                ps.setString(5, p.getEstado() != null ? p.getEstado() : "Disponible");
                ps.setString(6, p.getDescripcion());
                ps.setString(7, p.getTipo());

                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al insertar la propiedad.");
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Obtiene una propiedad por su ID asegurando que pertenezca al agente.
     */
    public Propiedad buscarPorIdYAgente(int idPropiedad, int idAgente) {
        String sql = "SELECT p.id_propiedad, p.id_agente, p.id_universidad, u.nombre AS nombre_universidad, "
                   + "p.direccion, p.precio, p.estado, p.descripcion, p.tipo "
                   + "FROM dbo.Propiedad p "
                   + "LEFT JOIN dbo.Universidad u ON p.id_universidad = u.id_universidad "
                   + "WHERE p.id_propiedad = ? AND p.id_agente = ?";

        try (Connection con = Conexion.conectar()) {
            if (con == null) return null;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, idPropiedad);
                ps.setInt(2, idAgente);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapearPropiedad(rs);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar la propiedad por ID y agente.");
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Obtiene el detalle completo de una propiedad junto con la información de contacto del propietario.
     */
    public Propiedad buscarDetallePorId(int idPropiedad) {
        String sql = "SELECT p.id_propiedad, p.id_agente, p.id_universidad, u.nombre AS nombre_universidad, "
                   + "p.direccion, p.precio, p.estado, p.descripcion, p.tipo, "
                   + "us.nombre AS nombre_agente, us.correo AS correo_agente, us.telefono AS telefono_agente "
                   + "FROM dbo.Propiedad p "
                   + "LEFT JOIN dbo.Universidad u ON p.id_universidad = u.id_universidad "
                   + "INNER JOIN dbo.Agente a ON p.id_agente = a.id_agente "
                   + "INNER JOIN dbo.Usuario us ON a.id_usuario = us.id_usuario "
                   + "WHERE p.id_propiedad = ?";

        try (Connection con = Conexion.conectar()) {
            if (con == null) return null;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, idPropiedad);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        Propiedad p = mapearPropiedad(rs);
                        p.setNombreAgente(rs.getString("nombre_agente"));
                        p.setCorreoAgente(rs.getString("correo_agente"));
                        p.setTelefonoAgente(rs.getString("telefono_agente"));
                        return p;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar el detalle de la propiedad.");
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Actualiza los datos de una propiedad verificando que pertenezca al agente.
     * @return true si se actualizó correctamente, false en caso contrario.
     */
    public boolean actualizar(Propiedad p) {
        String sql = "UPDATE dbo.Propiedad SET id_universidad = ?, direccion = ?, precio = ?, descripcion = ?, tipo = ? "
                   + "WHERE id_propiedad = ? AND id_agente = ?";

        try (Connection con = Conexion.conectar()) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                if (p.getIdUniversidad() != null) {
                    ps.setInt(1, p.getIdUniversidad());
                } else {
                    ps.setNull(1, Types.INTEGER);
                }
                ps.setString(2, p.getDireccion());
                ps.setBigDecimal(3, p.getPrecio());
                ps.setString(4, p.getDescripcion());
                ps.setString(5, p.getTipo());
                ps.setInt(6, p.getIdPropiedad());
                ps.setInt(7, p.getIdAgente());

                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar la propiedad.");
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Obtiene todas las propiedades publicadas por un agente específico.
     */
    public List<Propiedad> listarPorAgente(int idAgente) {
        List<Propiedad> propiedades = new ArrayList<>();
        String sql = "SELECT p.id_propiedad, p.id_agente, p.id_universidad, u.nombre AS nombre_universidad, "
                   + "p.direccion, p.precio, p.estado, p.descripcion, p.tipo "
                   + "FROM dbo.Propiedad p "
                   + "LEFT JOIN dbo.Universidad u ON p.id_universidad = u.id_universidad "
                   + "WHERE p.id_agente = ? "
                   + "ORDER BY p.id_propiedad DESC";

        try (Connection con = Conexion.conectar()) {
            if (con == null) return propiedades;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, idAgente);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        propiedades.add(mapearPropiedad(rs));
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al listar las propiedades del agente.");
            e.printStackTrace();
        }

        return propiedades;
    }

    /**
     * Obtiene todas las propiedades registradas, sin importar el agente.
     */
    public List<Propiedad> listarTodas() {
        List<Propiedad> propiedades = new ArrayList<>();
        String sql = "SELECT p.id_propiedad, p.id_agente, p.id_universidad, u.nombre AS nombre_universidad, "
                   + "p.direccion, p.precio, p.estado, p.descripcion, p.tipo "
                   + "FROM dbo.Propiedad p "
                   + "LEFT JOIN dbo.Universidad u ON p.id_universidad = u.id_universidad "
                   + "ORDER BY p.id_propiedad DESC";

        try (Connection con = Conexion.conectar()) {
            if (con == null) return propiedades;
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    propiedades.add(mapearPropiedad(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al listar las propiedades.");
            e.printStackTrace();
        }

        return propiedades;
    }

    /**
     * Lista todas las propiedades con los datos del propietario (para el panel de administración).
     */
    public List<Propiedad> listarTodasConPropietario() {
        List<Propiedad> propiedades = new ArrayList<>();
        String sql = "SELECT p.id_propiedad, p.id_agente, p.id_universidad, u.nombre AS nombre_universidad, "
                   + "p.direccion, p.precio, p.estado, p.descripcion, p.tipo, "
                   + "us.nombre AS nombre_agente, us.correo AS correo_agente "
                   + "FROM dbo.Propiedad p "
                   + "LEFT JOIN dbo.Universidad u ON p.id_universidad = u.id_universidad "
                   + "INNER JOIN dbo.Agente a ON p.id_agente = a.id_agente "
                   + "INNER JOIN dbo.Usuario us ON a.id_usuario = us.id_usuario "
                   + "ORDER BY p.id_propiedad DESC";

        try (Connection con = Conexion.conectar()) {
            if (con == null) return propiedades;
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Propiedad p = mapearPropiedad(rs);
                    p.setNombreAgente(rs.getString("nombre_agente"));
                    p.setCorreoAgente(rs.getString("correo_agente"));
                    propiedades.add(p);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al listar todas las propiedades para administrador.");
            e.printStackTrace();
        }

        return propiedades;
    }

    /**
     * Cuenta cuántas propiedades hay registradas en total.
     */
    public int contarTotal() {
        String sql = "SELECT COUNT(*) AS total FROM dbo.Propiedad";

        try (Connection con = Conexion.conectar()) {
            if (con == null) return 0;
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al contar las propiedades.");
            e.printStackTrace();
        }

        return 0;
    }

    /**
     * Cuenta cuántas propiedades hay en un estado específico (Disponible, Arrendado, Retirado).
     */
    public int contarPorEstado(String estado) {
        String sql = "SELECT COUNT(*) AS total FROM dbo.Propiedad WHERE estado = ?";

        try (Connection con = Conexion.conectar()) {
            if (con == null) return 0;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, estado);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt("total");
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al contar propiedades por estado.");
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Busca propiedades aplicando filtros opcionales (tipo, precios, estado, universidad).
     */
    public List<Propiedad> buscarConFiltros(String tipo, BigDecimal precioMin, BigDecimal precioMax, String estado, Integer idUniversidad) {
        List<Propiedad> propiedades = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
            "SELECT p.id_propiedad, p.id_agente, p.id_universidad, u.nombre AS nombre_universidad, "
          + "p.direccion, p.precio, p.estado, p.descripcion, p.tipo "
          + "FROM dbo.Propiedad p "
          + "LEFT JOIN dbo.Universidad u ON p.id_universidad = u.id_universidad "
          + "WHERE 1=1"
        );

        if (tipo != null && !tipo.isEmpty()) {
            sql.append(" AND p.tipo = ?");
        }
        if (precioMin != null) {
            sql.append(" AND p.precio >= ?");
        }
        if (precioMax != null) {
            sql.append(" AND p.precio <= ?");
        }
        if (estado != null && !estado.isEmpty()) {
            sql.append(" AND p.estado = ?");
        }
        if (idUniversidad != null) {
            sql.append(" AND p.id_universidad = ?");
        }
        sql.append(" ORDER BY p.id_propiedad DESC");

        try (Connection con = Conexion.conectar()) {
            if (con == null) return propiedades;
            try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
                int index = 1;
                if (tipo != null && !tipo.isEmpty()) {
                    ps.setString(index++, tipo);
                }
                if (precioMin != null) {
                    ps.setBigDecimal(index++, precioMin);
                }
                if (precioMax != null) {
                    ps.setBigDecimal(index++, precioMax);
                }
                if (estado != null && !estado.isEmpty()) {
                    ps.setString(index++, estado);
                }
                if (idUniversidad != null) {
                    ps.setInt(index++, idUniversidad);
                }

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        propiedades.add(mapearPropiedad(rs));
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar propiedades con filtros.");
            e.printStackTrace();
        }

        return propiedades;
    }

    /**
     * Actualiza el estado de una propiedad verificando que pertenezca al agente.
     */
    public boolean actualizarEstado(int idPropiedad, int idAgente, String nuevoEstado) {
        String sql = "UPDATE dbo.Propiedad SET estado = ? WHERE id_propiedad = ? AND id_agente = ?";

        try (Connection con = Conexion.conectar()) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, nuevoEstado);
                ps.setInt(2, idPropiedad);
                ps.setInt(3, idAgente);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar el estado de la propiedad.");
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Cambia el estado de cualquier propiedad por acción de moderación del administrador.
     */
    public boolean actualizarEstadoAdmin(int idPropiedad, String nuevoEstado) {
        String sql = "UPDATE dbo.Propiedad SET estado = ? WHERE id_propiedad = ?";

        try (Connection con = Conexion.conectar()) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, nuevoEstado);
                ps.setInt(2, idPropiedad);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar el estado desde administrador.");
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Elimina definitivamente una propiedad por moderación del administrador.
     */
    public boolean eliminarPorAdmin(int idPropiedad) {
        String sql = "DELETE FROM dbo.Propiedad WHERE id_propiedad = ?";

        try (Connection con = Conexion.conectar()) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, idPropiedad);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al eliminar propiedad desde administrador.");
            e.printStackTrace();
        }
        return false;
    }
}