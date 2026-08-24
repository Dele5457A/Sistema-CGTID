package utng.gtid232.adla.dao;

import org.mindrot.jbcrypt.BCrypt; 
import utng.gtid232.adla.conexion.ConexionBD;
import utng.gtid232.adla.modelo.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase de acceso a datos (DAO) para la entidad Usuario.
 * Gestiona operaciones de persistencia, consultas y validación con contraseñas cifradas (BCrypt).
 * 
 * <<fue hecha por Alan Palomino Mares>>
 */
public class UsuarioDAO {

    /*
     * Registra un nuevo usuario en la base de datos con contraseña cifrada
     */
    public boolean guardar(Usuario u) {
        String sql = "INSERT INTO Usuario (Nombre, Apellido, Usuario, Correo, Contraseña, Rol, Estado_Usuario) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, u.getNombre());
            ps.setString(2, u.getApellidos());
            ps.setString(3, u.getUsuario());
            ps.setString(4, u.getCorreo());
            ps.setString(5, u.getContrasena());
            ps.setString(6, u.getRol());
            ps.setString(7, u.getEstado());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error al registrar usuario: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /*
     * Verifica si un nombre de usuario ya se encuentra registrado en el sistema
     */
    public boolean existeUsuario(String usuarioStr) {
        String sql = "SELECT COUNT(*) FROM Usuario WHERE Usuario = ?";
        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuarioStr);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar existencia de usuario: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /*
     * Busca y retorna un objeto Usuario a partir de su nombre de usuario
     */
    public Usuario buscarPorUsuario(String usuarioStr) {
        String sql = "SELECT ID_Usuario, Nombre, Apellido, Usuario, Correo, Contraseña, Rol, Estado_Usuario FROM Usuario WHERE Usuario = ?";
        
        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, usuarioStr);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Usuario u = new Usuario();
                    u.setId(rs.getInt("ID_Usuario"));
                    u.setNombre(rs.getString("Nombre").trim());
                    u.setApellidos(rs.getString("Apellido").trim());
                    u.setUsuario(rs.getString("Usuario").trim());
                    u.setCorreo(rs.getString("Correo").trim());
                    u.setContrasena(rs.getString("Contraseña").trim());
                    u.setRol(rs.getString("Rol").trim());
                    u.setEstado(rs.getString("Estado_Usuario").trim());
                    return u;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar usuario: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /*
     * Obtiene una lista con todos los usuarios registrados en el sistema
     */
    public List<Usuario> obtenerTodos() {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT ID_Usuario, Nombre, Apellido, Usuario, Correo, Contraseña, Rol, Estado_Usuario FROM Usuario";

        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Usuario u = new Usuario();
                u.setId(rs.getInt("ID_Usuario"));
                u.setNombre(rs.getString("Nombre").trim());
                u.setApellidos(rs.getString("Apellido").trim());
                u.setUsuario(rs.getString("Usuario").trim());
                u.setCorreo(rs.getString("Correo").trim());
                u.setContrasena(rs.getString("Contraseña").trim());
                u.setRol(rs.getString("Rol").trim());
                u.setEstado(rs.getString("Estado_Usuario").trim());
                lista.add(u);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener usuarios: " + e.getMessage());
            e.printStackTrace();
        }
        return lista;
    }

    /*
     * Cambia el estado del usuario a 'Inactivo' en lugar de borrarlo físicamente.
     * Esto evita errores de integridad referencial con tablas de préstamos o auditoría.
     */
    public boolean eliminar(int idUsuario) {
        String sql = "UPDATE Usuario SET Estado_Usuario = 'Inactivo' WHERE ID_Usuario = ?";

        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error al desactivar/eliminar usuario: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /*
     * Valida las credenciales de inicio de sesión utilizando BCrypt.checkpw()
     */
    public Usuario validarLogin(String usuarioOrCorreo, String passwordIngresada) {
        String sql = "SELECT ID_Usuario, Nombre, Apellido, Usuario, Correo, Contraseña, Rol, Estado_Usuario " +
                     "FROM Usuario WHERE (Usuario = ? OR Correo = ?)";

        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, usuarioOrCorreo);
            ps.setString(2, usuarioOrCorreo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String estadoUsuario = rs.getString("Estado_Usuario").trim();
                    if (!"Activo".equalsIgnoreCase(estadoUsuario)) {
                        return null; 
                    }

                    String passwordBD = rs.getString("Contraseña").trim();
                    
                    // VALIDAMOS USANDO BCrypt
                    if (BCrypt.checkpw(passwordIngresada, passwordBD)) {
                        Usuario u = new Usuario();
                        u.setId(rs.getInt("ID_Usuario"));
                        u.setNombre(rs.getString("Nombre").trim());
                        u.setApellidos(rs.getString("Apellido").trim());
                        u.setUsuario(rs.getString("Usuario").trim());
                        u.setCorreo(rs.getString("Correo").trim());
                        u.setContrasena(passwordBD);
                        u.setRol(rs.getString("Rol").trim());
                        u.setEstado(estadoUsuario);
                        return u; 
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al validar login: " + e.getMessage());
            e.printStackTrace();
        }
        return null; 
    }

    /* Consulta y retorna el estado actual de un usuario específico por su nombre o correo */
    public String verificarEstadoUsuario(String usuarioOrCorreo) {
        String sql = "SELECT Estado_Usuario FROM Usuario WHERE Usuario = ? OR Correo = ?";
        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuarioOrCorreo);
            ps.setString(2, usuarioOrCorreo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("Estado_Usuario").trim();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /* Comprueba si existe al menos un usuario con rol de Administrador en la base de datos */
    public boolean existeAdministrador() {
        String sql = "SELECT COUNT(*) FROM Usuario WHERE Rol = 'Administrador'";

        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1) > 0; 
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar si existe administrador: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /* Actualiza el rol asignado a un usuario determinado */
    public boolean actualizarRol(int idUsuario, String nuevoRol) {
        String sql = "UPDATE Usuario SET Rol = ? WHERE ID_Usuario = ?";

        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nuevoRol);
            ps.setInt(2, idUsuario);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar rol: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /* Actualiza el estado operativo (activo/inactivo) de un usuario */
    public boolean actualizarEstado(int id, String nuevoEstado) {
        String sql = "UPDATE Usuario SET Estado_Usuario = ? WHERE ID_Usuario = ?";

        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nuevoEstado);
            ps.setInt(2, id);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar estado: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}