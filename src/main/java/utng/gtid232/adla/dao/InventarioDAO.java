package utng.gtid232.adla.dao;

import utng.gtid232.adla.conexion.ConexionBD;
import utng.gtid232.adla.modelo.Inventario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase de acceso a datos para la gestión del inventario de materiales y equipos.
 * Maneja las operaciones CRUD y consultas especializadas en la base de datos.
 * 
 * <<fue hecha por Alan Palomino Mares>>
 */
public class InventarioDAO {

    public List<Inventario> obtenerTodos() {
        List<Inventario> lista = new ArrayList<>();
        String sql = "SELECT ID_Material, Nombre_Material, Categoria, Cantidad, Estado FROM Inventario";

        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Inventario item = new Inventario();
                item.setIdInventario(rs.getString("ID_Material").trim());
                item.setNombre(rs.getString("Nombre_Material"));
                item.setCategoria(rs.getString("Categoria"));
                item.setCantidad(rs.getInt("Cantidad"));
                item.setEstado(rs.getString("Estado").trim());
                lista.add(item);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener inventario: " + e.getMessage());
            e.printStackTrace();
        }
        return lista;
    }

    public String obtenerNombrePorId(String idMat) {
        String sql = "SELECT Nombre_Material FROM Inventario WHERE ID_Material = ?";
        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, idMat);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("Nombre_Material").trim();
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar nombre por ID de material: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public int obtenerCantidadActual(String idMat) {
        int cantidad = 0;
        String sql = "SELECT Cantidad FROM Inventario WHERE ID_Material = ?";
        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, idMat);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    cantidad = rs.getInt("Cantidad");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener cantidad del producto: " + e.getMessage());
        }
        return cantidad;
    }

    /**
     * Obtiene la categoría de un material almacenada en la base de datos.
     */
    public String obtenerCategoriaPorId(String idMat) {
        String categoria = "";
        String sql = "SELECT Categoria FROM Inventario WHERE ID_Material = ?";
        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, idMat);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    categoria = rs.getString("Categoria");
                    if (categoria != null) {
                        categoria = categoria.trim();
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener la categoría del producto: " + e.getMessage());
            e.printStackTrace();
        }
        return categoria;
    }

    /**
     * Evalúa si un material pertenece a la categoría 'Consumible' o 'Consumibles'.
     * Retorna true si es consumible para evitar que reingrese stock en las devoluciones.
     */
    public boolean esConsumible(String idMat) {
        String categoria = obtenerCategoriaPorId(idMat);
        if (categoria == null) return false;
        String catLower = categoria.toLowerCase().trim();
        return catLower.contains("consumible");
    }

    public String obtenerEstadoPorId(String idMat) {
        String estado = "";
        String sql = "SELECT Estado FROM Inventario WHERE ID_Material = ?";
        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, idMat);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    estado = rs.getString("Estado");
                    if (estado != null) {
                        estado = estado.trim();
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener el estado del equipo: " + e.getMessage());
            e.printStackTrace();
        }
        return estado;
    }

    /**
     * Actualiza únicamente el estado físico (Disponible/Mantenimiento/Baja) de un material,
     * usado al registrar la condición en que fue devuelto un préstamo.
     */
    public boolean actualizarEstado(String idMat, String nuevoEstado) {
        String sql = "UPDATE Inventario SET Estado = ? WHERE ID_Material = ?";
        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setString(2, idMat);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar el estado del material: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean insertar(Inventario item) {
        String sql = "INSERT INTO Inventario (ID_Material, Nombre_Material, Categoria, Cantidad, Estado) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, item.getIdInventario());
            ps.setString(2, item.getNombre());
            ps.setString(3, item.getCategoria());
            ps.setInt(4, item.getCantidad());
            ps.setString(5, item.getEstado());

            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;

        } catch (SQLException e) {
            System.err.println("Error al insertar en SQL Server: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean actualizar(Inventario item) {
        String sql = "UPDATE Inventario SET Nombre_Material = ?, Categoria = ?, Cantidad = ?, Estado = ? WHERE ID_Material = ?";

        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, item.getNombre());
            ps.setString(2, item.getCategoria());
            ps.setInt(3, item.getCantidad());
            ps.setString(4, item.getEstado());
            ps.setString(5, item.getIdInventario());

            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;

        } catch (SQLException e) {
            System.err.println("Error al actualizar en SQL Server: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean eliminar(String id) {
        String sqlReporte = "DELETE FROM Reporte WHERE ID_Prestamo IN (SELECT ID_Prestamo FROM Prestamo WHERE ID_Material = ?)";
        String sqlPrestamo = "DELETE FROM Prestamo WHERE ID_Material = ?";
        String sqlInventario = "DELETE FROM Inventario WHERE ID_Material = ?";

        Connection con = null;
        try {
            con = ConexionBD.getInstancia().getConexion();
            con.setAutoCommit(false); // Iniciar transacción

            // 1. Borrar reportes vinculados a los préstamos de este material
            try (PreparedStatement psReporte = con.prepareStatement(sqlReporte)) {
                psReporte.setString(1, id);
                psReporte.executeUpdate();
            }

            // 2. Borrar préstamos vinculados al material
            try (PreparedStatement psPrestamo = con.prepareStatement(sqlPrestamo)) {
                psPrestamo.setString(1, id);
                psPrestamo.executeUpdate();
            }

            // 3. Borrar el material del inventario
            boolean eliminado;
            try (PreparedStatement psInventario = con.prepareStatement(sqlInventario)) {
                psInventario.setString(1, id);
                int filasAfectadas = psInventario.executeUpdate();
                eliminado = filasAfectadas > 0;
            }

            con.commit(); // Confirmar cambios si todo sale bien
            return eliminado;

        } catch (SQLException e) {
            if (con != null) {
                try {
                    con.rollback(); // Revertir cambios si hay error
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            System.err.println("Error al eliminar de SQL Server en cascada: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}