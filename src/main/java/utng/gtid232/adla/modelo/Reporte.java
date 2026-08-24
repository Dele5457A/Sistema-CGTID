package utng.gtid232.adla.modelo;

/**
 * Clase modelo que representa un reporte de actividad dentro del sistema ADLA,
 * almacenando su referencia, detalle, fecha de registro, hora, condición/estado y responsable,
 * así como los atributos correspondientes al historial de movimientos ambientales.
 * 
 * <<fue hecha por Ruben José Quintero Carrillo>>
 */
public class Reporte {
    private String referenciaId;
    private String detalleActividad;
    private String fechaRegistro;
    private String hora;
    private String condicion;
    private String responsable;

    // Campos específicos para el módulo de Desechos Ambientales (Kardex)
    private Object idMovimiento;
    private String codigoEquipo;
    private String nombreEquipo;
    private String accion;
    private Object cantidadKg;
    private String observaciones;
    private String tipoConsumible;

    /* Constructor vacío por defecto */
    public Reporte() {}

    /* Constructor que inicializa un reporte con los cuatro campos base */
    public Reporte(String referenciaId, String detalleActividad, String fechaRegistro, String responsable) {
        this.referenciaId = referenciaId;
        this.detalleActividad = detalleActividad;
        this.fechaRegistro = fechaRegistro;
        this.responsable = responsable;
    }

    /* Constructor completo que incluye hora y condición */
    public Reporte(String referenciaId, String detalleActividad, String fechaRegistro, String hora, String condicion, String responsable) {
        this.referenciaId = referenciaId;
        this.detalleActividad = detalleActividad;
        this.fechaRegistro = fechaRegistro;
        this.hora = hora;
        this.condicion = condicion;
        this.responsable = responsable;
    }

    /* Getters y Setters Base */
    public String getReferenciaId() { return referenciaId; }
    public void setReferenciaId(String referenciaId) { this.referenciaId = referenciaId; }

    public String getDetalleActividad() { return detalleActividad; }
    public void setDetalleActividad(String detalleActividad) { this.detalleActividad = detalleActividad; }

    public String getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(String fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public String getHora() { return hora; }
    public void setHora(String hora) { this.hora = hora; }

    public String getCondicion() { return condicion; }
    public void setCondicion(String condicion) { this.condicion = condicion; }

    public String getResponsable() { return responsable; }
    public void setResponsable(String responsable) { this.responsable = responsable; }

    // --- GETTERS Y SETTERS PARA EL MÓDULO DE DESECHOS AMBIENTALES ---
    public Object getIdMovimiento() { return idMovimiento != null ? idMovimiento : referenciaId; }
    public void setIdMovimiento(Object idMovimiento) { this.idMovimiento = idMovimiento; }

    public String getCodigoEquipo() { return codigoEquipo != null ? codigoEquipo : detalleActividad; }
    public void setCodigoEquipo(String codigoEquipo) { this.codigoEquipo = codigoEquipo; }

    public String getNombreEquipo() { return nombreEquipo != null ? nombreEquipo : responsable; }
    public void setNombreEquipo(String nombreEquipo) { this.nombreEquipo = nombreEquipo; }

    public String getAccion() { return accion != null ? accion : condicion; }
    public void setAccion(String accion) { this.accion = accion; }

    public Object getCantidadKg() { return cantidadKg != null ? cantidadKg : hora; }
    public void setCantidadKg(Object cantidadKg) { this.cantidadKg = cantidadKg; }

    public String getObservaciones() { return observaciones != null ? observaciones : detalleActividad; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public String getTipoConsumible() { return tipoConsumible != null ? tipoConsumible : condicion; }
    public void setTipoConsumible(String tipoConsumible) { this.tipoConsumible = tipoConsumible; }
}