package utng.gtid232.adla.dao;

import utng.gtid232.adla.conexion.ConexionBD;
import utng.gtid232.adla.modelo.DesechoAmbiental;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Clase DAO encargada de gestionar las operaciones de base de datos para el módulo
 * de gestión ambiental y kardex de desechos (bajas, reciclaje y confinamiento).
 * 
 * <<Fue hecha por Alan Palomino Mares>>
 */
public class DesechoAmbientalDAO {

    public List<DesechoAmbiental> listarHistorialKardex() {
        List<DesechoAmbiental> lista = new ArrayList<>();
        
        String sql = "SELECT d.ID_Movimiento, TRIM(d.ID_Material) AS ID_Material, " +
                     "IFNULL(i.Nombre_Material, 'Sin Nombre') AS Nombre_Material, " +
                     "d.Tipo_Accion, d.Cantidad_Kg, d.Observaciones, d.Fecha_Registro, " +
                     "d.ID_Usuario, IFNULL(i.Categoria, 'N/A') AS Categoria " +
                     "FROM DesechoAmbiental d " +
                     "LEFT JOIN Inventario i ON LOWER(TRIM(d.ID_Material)) = LOWER(TRIM(i.ID_Material)) " +
                     "ORDER BY d.ID_Movimiento DESC";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                DesechoAmbiental d = new DesechoAmbiental();
                d.setIdMovimiento(rs.getInt("ID_Movimiento"));
                d.setIdMaterial(rs.getString("ID_Material"));
                d.setNombreEquipo(rs.getString("Nombre_Material"));
                d.setTipoAccion(rs.getString("Tipo_Accion"));
                d.setCantidadKg(rs.getDouble("Cantidad_Kg"));
                d.setObservaciones(rs.getString("Observaciones"));
                d.setIdUsuario(rs.getInt("ID_Usuario"));
                d.setCategoriaConsumible(rs.getString("Categoria"));
                
                // Manejo seguro del timestamp en SQLite para evitar "Error parsing time stamp"
                String fechaStr = rs.getString("Fecha_Registro");
                if (fechaStr != null && !fechaStr.trim().isEmpty()) {
                    try {
                        // Formatos comunes de timestamp en SQLite
                        SimpleDateFormat format;
                        if (fechaStr.contains("T")) {
                            format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
                        } else if (fechaStr.contains(":")) {
                            format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                        } else {
                            format = new SimpleDateFormat("yyyy-MM-dd");
                        }
                        Date parsedDate = format.parse(fechaStr);
                        d.setFechaRegistro(new java.sql.Date(parsedDate.getTime()));
                    } catch (Exception ex) {
                        d.setFechaRegistro(new java.sql.Date(System.currentTimeMillis()));
                    }
                } else {
                    d.setFechaRegistro(new java.sql.Date(System.currentTimeMillis()));
                }
                
                lista.add(d);
            }
        } catch (SQLException e) {
            System.err.println("Error al listar Kardex Ambiental: " + e.getMessage());
        }
        return lista;
    }

    public DesechoAmbiental buscarEquipoPorCodigo(String idMaterial) {
        String sql = "SELECT TRIM(ID_Material) AS ID_Material, Nombre_Material, TRIM(Estado) AS Estado " +
                     "FROM Inventario WHERE LOWER(TRIM(ID_Material)) = LOWER(?)";
                     
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, idMaterial.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    DesechoAmbiental d = new DesechoAmbiental();
                    d.setIdMaterial(rs.getString("ID_Material"));
                    d.setNombreEquipo(rs.getString("Nombre_Material"));
                    d.setEstadoMaterial(rs.getString("Estado"));
                    return d;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar equipo: " + e.getMessage());
        }
        return null;
    }

    public int obtenerOcrearUsuarioValido() {
        String sqlBuscar = "SELECT ID_Usuario FROM Usuario LIMIT 1";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sqlBuscar);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt("ID_Usuario");
            } else {
                String sqlInsert = "INSERT INTO Usuario (Nombre, Apellido, Usuario, Correo, Contraseña, Rol, Estado_Usuario) " +
                                   "VALUES ('Admin', 'Sistema', 'admin', 'admin@utng.edu.mx', 'admin123', 'Administrador', 'Activo')";
                try (PreparedStatement psIns = con.prepareStatement(sqlInsert, PreparedStatement.RETURN_GENERATED_KEYS)) {
                    psIns.executeUpdate();
                    try (ResultSet rsKey = psIns.getGeneratedKeys()) {
                        if (rsKey.next()) return rsKey.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener o crear usuario: " + e.getMessage());
        }
        return 1;
    }

    public boolean registrarDesecho(DesechoAmbiental desecho) {
        // Se asegura el guardado del timestamp explícito si no hay DEFAULT automático activo
        String sql = "INSERT INTO DesechoAmbiental (ID_Material, Tipo_Accion, Cantidad_Kg, Observaciones, Fecha_Registro, ID_Usuario) " +
                     "VALUES (?, ?, ?, ?, datetime('now', 'localtime'), ?)";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, desecho.getIdMaterial().trim());
            ps.setString(2, desecho.getTipoAccion());
            ps.setDouble(3, desecho.getCantidadKg());
            ps.setString(4, desecho.getObservaciones());
            ps.setInt(5, desecho.getIdUsuario());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al registrar desecho: " + e.getMessage());
            return false;
        }
    }

    public boolean modificarDesecho(DesechoAmbiental desecho) {
        String sql = "UPDATE DesechoAmbiental SET Tipo_Accion = ?, Cantidad_Kg = ?, Observaciones = ? " +
                     "WHERE ID_Movimiento = ?";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, desecho.getTipoAccion());
            ps.setDouble(2, desecho.getCantidadKg());
            ps.setString(3, desecho.getObservaciones());
            ps.setInt(4, desecho.getIdMovimiento());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al modificar desecho: " + e.getMessage());
            return false;
        }
    }
}