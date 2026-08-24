package utng.gtid232.adla.dao;

import utng.gtid232.adla.conexion.ConexionBD;
import utng.gtid232.adla.modelo.Prestamo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase de acceso a datos para la gestión y control de los préstamos de materiales.
 * Maneja las operaciones CRUD, transacciones de eliminación y conteo de registros activos.
 * 
 * <<fue hecha por Alan Palomino Mares>>
 */
public class PrestamoDAO {

    public List<Prestamo> obtenerTodos() {
        List<Prestamo> lista = new ArrayList<>();
        String sql = "SELECT ID_Prestamo, ID_Material, Usuario_Prestamo, Cantidad_Prestamo, Fecha_Prestamo, Fecha_Devolucion, Estado_Prestamo, Condicion_Devolucion FROM Prestamo";

        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Prestamo p = new Prestamo();
                p.setIdPrestamo(rs.getString("ID_Prestamo"));
                p.setIdMaterial(rs.getString("ID_Material"));
                p.setUsuario(rs.getString("Usuario_Prestamo"));
                p.setCantidad(rs.getInt("Cantidad_Prestamo"));
                
                java.sql.Date fechaSql = rs.getDate("Fecha_Prestamo");
                if (fechaSql != null) {
                    p.setFechaPrestamo(fechaSql.toLocalDate());
                }

                java.sql.Date fechaDevSql = rs.getDate("Fecha_Devolucion");
                if (fechaDevSql != null) {
                    p.setFechaDevolucion(fechaDevSql.toLocalDate());
                }
                
                p.setEstado(rs.getString("Estado_Prestamo"));
                p.setCondicionDevolucion(rs.getString("Condicion_Devolucion"));
                lista.add(p);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener préstamos: " + e.getMessage());
            e.printStackTrace();
        }
        return lista;
    }

    public boolean insertar(Prestamo p) {
        String sql = "INSERT INTO Prestamo (ID_Prestamo, ID_Material, Usuario_Prestamo, Cantidad_Prestamo, Fecha_Prestamo, Fecha_Devolucion, Estado_Prestamo, Condicion_Devolucion) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, p.getIdPrestamo());
            ps.setString(2, p.getIdMaterial());
            ps.setString(3, p.getUsuario());
            ps.setInt(4, p.getCantidad());
            
            if (p.getFechaPrestamo() != null) {
                ps.setDate(5, java.sql.Date.valueOf(p.getFechaPrestamo()));
            } else {
                ps.setDate(5, java.sql.Date.valueOf(LocalDate.now()));
            }

            if (p.getFechaDevolucion() != null) {
                ps.setDate(6, java.sql.Date.valueOf(p.getFechaDevolucion()));
            } else {
                ps.setNull(6, java.sql.Types.DATE);
            }
            
            ps.setString(7, p.getEstado());
            ps.setString(8, p.getCondicionDevolucion());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al insertar préstamo: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean actualizar(Prestamo p) {
        String sql = "UPDATE Prestamo SET ID_Material = ?, Usuario_Prestamo = ?, Cantidad_Prestamo = ?, Fecha_Prestamo = ?, Fecha_Devolucion = ?, Estado_Prestamo = ?, Condicion_Devolucion = ? WHERE ID_Prestamo = ?";

        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, p.getIdMaterial());
            ps.setString(2, p.getUsuario());
            ps.setInt(3, p.getCantidad());
            
            if (p.getFechaPrestamo() != null) {
                ps.setDate(4, java.sql.Date.valueOf(p.getFechaPrestamo()));
            } else {
                ps.setNull(4, java.sql.Types.DATE);
            }

            if (p.getFechaDevolucion() != null) {
                ps.setDate(5, java.sql.Date.valueOf(p.getFechaDevolucion()));
            } else {
                ps.setNull(5, java.sql.Types.DATE);
            }

            ps.setString(6, p.getEstado());
            ps.setString(7, p.getCondicionDevolucion());
            ps.setString(8, p.getIdPrestamo());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar préstamo: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean eliminar(String idPrestamo) {
        String sqlReportes = "DELETE FROM Reporte WHERE ID_Prestamo = ?";
        String sqlPrestamo = "DELETE FROM Prestamo WHERE ID_Prestamo = ?";

        try (Connection con = ConexionBD.getInstancia().getConexion()) {
            con.setAutoCommit(false);

            try (PreparedStatement psReportes = con.prepareStatement(sqlReportes);
                 PreparedStatement psPrestamo = con.prepareStatement(sqlPrestamo)) {

                psReportes.setString(1, idPrestamo);
                psReportes.executeUpdate();

                psPrestamo.setString(1, idPrestamo);
                int filasAfectadas = psPrestamo.executeUpdate();

                con.commit();
                return filasAfectadas > 0;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.err.println("Error al eliminar préstamo y sus dependencias: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public int contarPrestamosActivos() {
        int total = 0;
        String sql = "SELECT COUNT(*) FROM Prestamo WHERE Estado_Prestamo = 'Activo'";
        
        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            if (rs.next()) {
                total = rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error al contar préstamos activos: " + e.getMessage());
            e.printStackTrace();
        }
        return total;
    }
}