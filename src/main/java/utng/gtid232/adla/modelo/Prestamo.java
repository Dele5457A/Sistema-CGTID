package utng.gtid232.adla.modelo;

import java.time.LocalDate;

/**
 * Clase modelo que representa el registro de un préstamo de material dentro del sistema ADLA,
 * incluyendo detalles del usuario, fechas, cantidades y estado actual.
 * 
 * <<fue hecha por Ruben José Quintero Carrillo>>
 */
public class Prestamo {

    private String idPrestamo;
    private String usuario;       
    private int cantidad; 
    private LocalDate fechaPrestamo;
    private LocalDate fechaDevolucion;
    private String estado;        
    private String idMaterial;    
    private String condicionDevolucion;

    public Prestamo() {}

    public Prestamo(String idPrestamo, String usuario, int cantidad, LocalDate fechaPrestamo, 
                    LocalDate fechaDevolucion, String estado, String idMaterial, String condicionDevolucion) {
        this.idPrestamo = idPrestamo;
        this.usuario = usuario;
        this.cantidad = cantidad;
        this.fechaPrestamo = fechaPrestamo;
        this.fechaDevolucion = fechaDevolucion;
        this.estado = estado;
        this.idMaterial = idMaterial;
        this.condicionDevolucion = condicionDevolucion;
    }

    public String getIdPrestamo() { 
        return idPrestamo; 
    }
    
    public void setIdPrestamo(String idPrestamo) { 
        this.idPrestamo = idPrestamo; 
    }

    public String getUsuario() { 
        return usuario; 
    }
    
    public void setUsuario(String usuario) { 
        this.usuario = usuario; 
    }

    public int getCantidad() { 
        return cantidad; 
    }
    
    public void setCantidad(int cantidad) { 
        this.cantidad = cantidad; 
    }

    public LocalDate getFechaPrestamo() { 
        return fechaPrestamo; 
    }
    
    public void setFechaPrestamo(LocalDate fechaPrestamo) { 
        this.fechaPrestamo = fechaPrestamo; 
    }

    public LocalDate getFechaDevolucion() { 
        return fechaDevolucion; 
    }
    
    public void setFechaDevolucion(LocalDate fechaDevolucion) { 
        this.fechaDevolucion = fechaDevolucion; 
    }

    public String getEstado() { 
        return estado; 
    }
    
    public void setEstado(String estado) { 
        this.estado = estado; 
    }

    public String getIdMaterial() { 
        return idMaterial; 
    }
    
    public void setIdMaterial(String idMaterial) { 
        this.idMaterial = idMaterial; 
    }

    public String getCondicionDevolucion() { 
        return condicionDevolucion; 
    }
    
    public void setCondicionDevolucion(String condicionDevolucion) { 
        this.condicionDevolucion = condicionDevolucion; 
    }

    @Override
    public String toString() {
        return "Prestamo #" + idPrestamo + " - Mat: " + idMaterial + " (Cant: " + cantidad + ")";
    }
}