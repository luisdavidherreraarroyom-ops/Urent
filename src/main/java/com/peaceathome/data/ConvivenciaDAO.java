package com.peaceathome.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.LinkedHashMap;
import java.util.Map;

import com.peaceathome.conexion.Conexion;
import com.peaceathome.model.RespuestaConvivencia;

public class ConvivenciaDAO {

    /**
     * Guarda las 5 respuestas del estudiante o las actualiza si ya realizo el test.
     */
    public boolean guardarOActualizar(RespuestaConvivencia r) {
        String sql = "MERGE dbo.RespuestasConvivencia AS target " +
                     "USING (SELECT ? AS id_usuario) AS source " +
                     "ON (target.id_usuario = source.id_usuario) " +
                     "WHEN MATCHED THEN " +
                     "    UPDATE SET p1_horarios = ?, p2_orden = ?, p3_visitas = ?, " +
                     "               p4_mascotas = ?, p5_fumar = ?, fecha_actualizacion = SYSDATETIME() " +
                     "WHEN NOT MATCHED THEN " +
                     "    INSERT (id_usuario, p1_horarios, p2_orden, p3_visitas, p4_mascotas, p5_fumar) " +
                     "    VALUES (?, ?, ?, ?, ?, ?);";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (con == null) return false;

            ps.setInt(1, r.getIdUsuario());
            ps.setInt(2, r.getP1Horarios());
            ps.setInt(3, r.getP2Orden());
            ps.setInt(4, r.getP3Visitas());
            ps.setInt(5, r.getP4Mascotas());
            ps.setInt(6, r.getP5Fumar());

            ps.setInt(7, r.getIdUsuario());
            ps.setInt(8, r.getP1Horarios());
            ps.setInt(9, r.getP2Orden());
            ps.setInt(10, r.getP3Visitas());
            ps.setInt(11, r.getP4Mascotas());
            ps.setInt(12, r.getP5Fumar());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al guardar test de convivencia: " + e.getMessage());
            return false;
        }
    }

    /**
     * Consulta las respuestas guardadas de un usuario especifico.
     */
    public RespuestaConvivencia obtenerPorUsuario(int idUsuario) {
        String sql = "SELECT id_respuesta, id_usuario, p1_horarios, p2_orden, p3_visitas, " +
                     "p4_mascotas, p5_fumar, fecha_actualizacion " +
                     "FROM dbo.RespuestasConvivencia WHERE id_usuario = ?";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (con == null) return null;

            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    RespuestaConvivencia r = new RespuestaConvivencia();
                    r.setIdRespuesta(rs.getInt("id_respuesta"));
                    r.setIdUsuario(rs.getInt("id_usuario"));
                    r.setP1Horarios(rs.getInt("p1_horarios"));
                    r.setP2Orden(rs.getInt("p2_orden"));
                    r.setP3Visitas(rs.getInt("p3_visitas"));
                    r.setP4Mascotas(rs.getInt("p4_mascotas"));
                    r.setP5Fumar(rs.getInt("p5_fumar"));
                    Timestamp ts = rs.getTimestamp("fecha_actualizacion");
                    if (ts != null) {
                        r.setFechaActualizacion(ts.toLocalDateTime());
                    }
                    return r;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al consultar test de convivencia: " + e.getMessage());
        }
        return null;
    }

    /**
     * Calcula el porcentaje de compatibilidad (0 a 100) entre dos perfiles.
     * Diferencia maxima por pregunta = 4; total maximo en 5 preguntas = 20.
     */
    public static int calcularPorcentajeCompatibilidad(RespuestaConvivencia a, RespuestaConvivencia b) {
        if (a == null || b == null) return 0;
        int diffTotal = Math.abs(a.getP1Horarios() - b.getP1Horarios())
                      + Math.abs(a.getP2Orden() - b.getP2Orden())
                      + Math.abs(a.getP3Visitas() - b.getP3Visitas())
                      + Math.abs(a.getP4Mascotas() - b.getP4Mascotas())
                      + Math.abs(a.getP5Fumar() - b.getP5Fumar());

        double afinidad = (1.0 - (diffTotal / 20.0)) * 100.0;
        return (int) Math.round(afinidad);
    }

    /**
     * Compara al estudiante actual contra los demas estudiantes que ya completaron el test.
     * Retorna un mapa ordenado con "Nombre (Carrera)" -> porcentaje de compatibilidad.
     */
    public Map<String, Integer> obtenerAfinidadesConOtrosEstudiantes(int idUsuarioActual) {
        Map<String, Integer> resultados = new LinkedHashMap<>();
        RespuestaConvivencia actual = obtenerPorUsuario(idUsuarioActual);
        if (actual == null) return resultados;

        String sql = "SELECT u.nombre, u.carrera, rc.p1_horarios, rc.p2_orden, " +
                     "rc.p3_visitas, rc.p4_mascotas, rc.p5_fumar " +
                     "FROM dbo.RespuestasConvivencia rc " +
                     "INNER JOIN dbo.Usuario u ON rc.id_usuario = u.id_usuario " +
                     "WHERE rc.id_usuario <> ?";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (con == null) return resultados;

            ps.setInt(1, idUsuarioActual);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RespuestaConvivencia otro = new RespuestaConvivencia();
                    otro.setP1Horarios(rs.getInt("p1_horarios"));
                    otro.setP2Orden(rs.getInt("p2_orden"));
                    otro.setP3Visitas(rs.getInt("p3_visitas"));
                    otro.setP4Mascotas(rs.getInt("p4_mascotas"));
                    otro.setP5Fumar(rs.getInt("p5_fumar"));

                    int porcentaje = calcularPorcentajeCompatibilidad(actual, otro);
                    String nombre = rs.getString("nombre");
                    String carrera = rs.getString("carrera");
                    String etiqueta = (carrera != null && !carrera.isBlank())
                            ? nombre + " (" + carrera + ")"
                            : nombre;

                    resultados.put(etiqueta, porcentaje);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al calcular afinidades: " + e.getMessage());
        }
        return resultados;
    }
}