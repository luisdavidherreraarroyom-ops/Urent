package com.peaceathome.data;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import org.mindrot.jbcrypt.BCrypt;

import com.peaceathome.conexion.Conexion;
import com.peaceathome.model.Usuario;

public class UsuarioDAO {

    /**
     * Método para validar las credenciales del Login
     * @param correoIngresado El correo que el usuario digita en la vista
     * @param contrasenaIngresada La clave en texto plano que el usuario digita
     * @return true si las credenciales son correctas, false si no.
     */
    public boolean iniciarSesion(String correoIngresado, String contrasenaIngresada) {
        String sql = "SELECT contrasena FROM dbo.Usuario WHERE correo = ?";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, correoIngresado);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String hashBaseDatos = rs.getString("contrasena");
                    return BCrypt.checkpw(contrasenaIngresada, hashBaseDatos);
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al consultar las credenciales en la base de datos.");
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Valida las credenciales y devuelve el usuario completo (con su rol).
     * @param correo El correo que el usuario digita
     * @param contrasenaIngresada La clave en texto plano que el usuario digita
     * @return el Usuario (sin la contraseña) si las credenciales son correctas, o null si no
     */
    public Usuario autenticar(String correo, String contrasenaIngresada) {
        if (correo == null || correo.isEmpty()
                || contrasenaIngresada == null || contrasenaIngresada.isEmpty()) {
            return null;
        }

        String sql = "SELECT id_usuario, nombre, correo, contrasena, rol, telefono, activo "
                   + "FROM dbo.Usuario WHERE correo = ?";

        try (Connection con = Conexion.conectar()) {

            if (con == null) {
                System.err.println("❌ No hay conexión a la base de datos (revisa las variables de entorno).");
                return null;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, correo);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        String hash = rs.getString("contrasena");

                        boolean coincide;
                        try {
                            coincide = BCrypt.checkpw(contrasenaIngresada, hash);
                        } catch (IllegalArgumentException e) {
                            // Contraseña guardada sin hash BCrypt válido
                            System.err.println("❌ El usuario tiene una contraseña sin formato BCrypt válido.");
                            return null;
                        }

                        if (coincide) {
                            if (!rs.getBoolean("activo")) {                                                 
                                return null;
                        }
                            Usuario u = new Usuario();
                            u.setIdUsuario(rs.getInt("id_usuario"));
                            u.setNombre(rs.getString("nombre"));
                            u.setCorreo(rs.getString("correo"));
                            u.setRol(rs.getString("rol"));
                            u.setTelefono(rs.getString("telefono"));
                            return u; // la contraseña NO se devuelve
                        }
                    }
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al autenticar al usuario.");
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Verifica si ya existe un usuario registrado con ese correo.
     * @param correo El correo a verificar
     * @return true si el correo ya está registrado, false si está libre
     */
    public boolean existeCorreo(String correo) {
        String sql = "SELECT id_usuario FROM dbo.Usuario WHERE correo = ?";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, correo);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next(); // true si encontró una fila, false si no
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al verificar existencia de correo.");
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Inserta un nuevo usuario con su perfil, hasheando la contraseña con BCrypt.
     * Si el rol es "vendedor", crea también su fila en Agente (todo en una transacción).
     * @param usuario Objeto Usuario con los datos ingresados (contrasena en texto plano)
     * @return true si el registro fue exitoso, false si hubo error
     */
    public boolean registrarUsuario(Usuario usuario) {
        String sqlUsuario = "INSERT INTO dbo.Usuario "
                + "(nombre, correo, contrasena, rol, telefono, id_universidad, carrera, semestre) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        String sqlAgente = "INSERT INTO dbo.Agente (id_usuario) VALUES (?)";

        // Nunca guardamos la contraseña en texto plano
        String hash = BCrypt.hashpw(usuario.getContrasena(), BCrypt.gensalt());

        try (Connection con = Conexion.conectar()) {

            if (con == null) {
                System.err.println("❌ No hay conexión a la base de datos (revisa las variables de entorno).");
                return false;
            }

            con.setAutoCommit(false);

            try (PreparedStatement ps = con.prepareStatement(sqlUsuario, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, usuario.getNombre());
                ps.setString(2, usuario.getCorreo());
                ps.setString(3, hash);
                ps.setString(4, usuario.getRol());
                ps.setString(5, usuario.getTelefono());

                if (usuario.getIdUniversidad() != null) {
                    ps.setInt(6, usuario.getIdUniversidad());
                } else {
                    ps.setNull(6, Types.INTEGER);
                }
                if (usuario.getCarrera() != null) {
                    ps.setString(7, usuario.getCarrera());
                } else {
                    ps.setNull(7, Types.VARCHAR);
                }
                if (usuario.getSemestre() != null) {
                    ps.setInt(8, usuario.getSemestre());
                } else {
                    ps.setNull(8, Types.TINYINT);
                }

                if (ps.executeUpdate() == 0) {
                    con.rollback();
                    return false;
                }

                int idNuevo = 0;
                try (ResultSet claves = ps.getGeneratedKeys()) {
                    if (claves.next()) {
                        idNuevo = claves.getInt(1);
                    }
                }

                // El vendedor necesita una fila en Agente para poder publicar propiedades
                if ("vendedor".equals(usuario.getRol())) {
                    if (idNuevo == 0) {
                        con.rollback();
                        return false;
                    }
                    try (PreparedStatement psAgente = con.prepareStatement(sqlAgente)) {
                        psAgente.setInt(1, idNuevo);
                        psAgente.executeUpdate();
                    }
                }

                con.commit();
                return true;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al registrar el usuario en la base de datos.");
            e.printStackTrace();
        }

        return false;
    }


    /**
     * Consulta los datos completos de un usuario por su ID (incluyendo perfil académico).
     */
    public Usuario buscarPorId(int idUsuario) {
        String sql = "SELECT id_usuario, nombre, correo, rol, telefono, id_universidad, carrera, semestre "
                   + "FROM dbo.Usuario WHERE id_usuario = ?";

        try (Connection con = Conexion.conectar()) {
            if (con == null) return null;

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, idUsuario);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        Usuario u = new Usuario();
                        u.setIdUsuario(rs.getInt("id_usuario"));
                        u.setNombre(rs.getString("nombre"));
                        u.setCorreo(rs.getString("correo"));
                        u.setRol(rs.getString("rol"));
                        u.setTelefono(rs.getString("telefono"));

                        int idUni = rs.getInt("id_universidad");
                        if (!rs.wasNull()) u.setIdUniversidad(idUni);

                        u.setCarrera(rs.getString("carrera"));

                        int sem = rs.getInt("semestre");
                        if (!rs.wasNull()) u.setSemestre(sem);

                        return u;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al consultar usuario por ID.");
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Actualiza el perfil académico y teléfono del estudiante.
     */
    public boolean actualizarPerfilEstudiante(int idUsuario, String telefono, Integer idUniversidad, String carrera, Integer semestre) {
        String sql = "UPDATE dbo.Usuario SET telefono = ?, id_universidad = ?, carrera = ?, semestre = ? "
                   + "WHERE id_usuario = ?";

        try (Connection con = Conexion.conectar()) {
            if (con == null) return false;

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, telefono);

                if (idUniversidad != null) {
                    ps.setInt(2, idUniversidad);
                } else {
                    ps.setNull(2, Types.INTEGER);
                }

                if (carrera != null && !carrera.isBlank()) {
                    ps.setString(3, carrera.trim());
                } else {
                    ps.setNull(3, Types.VARCHAR);
                }

                if (semestre != null) {
                    ps.setInt(4, semestre);
                } else {
                    ps.setNull(4, Types.TINYINT);
                }

                ps.setInt(5, idUsuario);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar el perfil del estudiante.");
            e.printStackTrace();
        }
        return false;
    }

   /**
     * Cuenta cuántos usuarios hay registrados en la plataforma.
     */
    public int contarTotal() {
        String sql = "SELECT COUNT(*) AS total FROM dbo.Usuario";

        try (Connection con = Conexion.conectar()) {
            if (con == null) return 0;
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al contar usuarios.");
            e.printStackTrace();
        }
        return 0;
    } 

                /**
 * Lista todos los usuarios registrados (para administración).
 */
public List<Usuario> listarTodos() {
    List<Usuario> lista = new ArrayList<>();
    String sql = "SELECT id_usuario, nombre, correo, rol, telefono, activo "
               + "FROM dbo.Usuario ORDER BY id_usuario DESC";

    try (Connection con = Conexion.conectar()) {
        if (con == null) return lista;
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Usuario u = new Usuario();
                u.setIdUsuario(rs.getInt("id_usuario"));
                u.setNombre(rs.getString("nombre"));
                u.setCorreo(rs.getString("correo"));
                u.setRol(rs.getString("rol"));
                u.setTelefono(rs.getString("telefono"));
                u.setActivo(rs.getBoolean("activo"));
                lista.add(u);
            }
        }
    } catch (SQLException e) {
        System.err.println("❌ Error al listar usuarios.");
        e.printStackTrace();
    }
    return lista;
}

/**
 * Cambia el rol de un usuario (estudiante, vendedor, administrador).
 */
public boolean actualizarRol(int idUsuario, String nuevoRol) {
    String sql = "UPDATE dbo.Usuario SET rol = ? WHERE id_usuario = ?";

    try (Connection con = Conexion.conectar()) {
        if (con == null) return false;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nuevoRol);
            ps.setInt(2, idUsuario);
            return ps.executeUpdate() > 0;
        }
    } catch (SQLException e) {
        System.err.println("❌ Error al actualizar rol de usuario.");
        e.printStackTrace();
    }
    return false;
}

/**
 * Activa o desactiva la cuenta de un usuario.
 */
public boolean actualizarEstadoActivo(int idUsuario, boolean activo) {
    String sql = "UPDATE dbo.Usuario SET activo = ? WHERE id_usuario = ?";

    try (Connection con = Conexion.conectar()) {
        if (con == null) return false;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, activo);
            ps.setInt(2, idUsuario);
            return ps.executeUpdate() > 0;
        }
    } catch (SQLException e) {
        System.err.println("❌ Error al cambiar estado del usuario.");
        e.printStackTrace();
    }
    return false;
}  



}