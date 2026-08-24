package utng.gtid232.adla.modelo;

import java.sql.Date;

/**
 * Clase modelo que representa un registro de desecho ambiental o movimiento en el kardex ecológico.
 * 
 * <<Fue hecha por Ruben José Quintero Carrillo>>
 */
public class DesechoAmbiental {
    private int idMovimiento;
    private String idMaterial;
    private String nombreEquipo;
    private String tipoAccion;
    private double cantidadKg;
    private String observaciones;
    private Date fechaRegistro;
    private int idUsuario;
    private String categoriaConsumible;
    private String estadoMaterial; // <--- Atributo nuevo

    public DesechoAmbiental() {}

    // Getters y Setters
    public int getIdMovimiento() { return idMovimiento; }
    public void setIdMovimiento(int idMovimiento) { this.idMovimiento = idMovimiento; }

    public String getIdMaterial() { return idMaterial; }
    public void setIdMaterial(String idMaterial) { this.idMaterial = idMaterial; }

    public String getNombreEquipo() { return nombreEquipo; }
    public void setNombreEquipo(String nombreEquipo) { this.nombreEquipo = nombreEquipo; }

    public String getTipoAccion() { return tipoAccion; }
    public void setTipoAccion(String tipoAccion) { this.tipoAccion = tipoAccion; }

    public double getCantidadKg() { return cantidadKg; }
    public void setCantidadKg(double cantidadKg) { this.cantidadKg = cantidadKg; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public Date getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(Date fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public String getCategoriaConsumible() { return categoriaConsumible; }
    public void setCategoriaConsumible(String categoriaConsumible) { this.categoriaConsumible = categoriaConsumible; }

    public String getEstadoMaterial() { return estadoMaterial; }
    public void setEstadoMaterial(String estadoMaterial) { this.estadoMaterial = estadoMaterial; }
}