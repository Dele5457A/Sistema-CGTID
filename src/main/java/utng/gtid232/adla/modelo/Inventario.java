package utng.gtid232.adla.modelo;

/**
 * Clase modelo que representa los elementos o materiales dentro del inventario del sistema ADLA,
 * almacenando su identificación, nombre, categoría, existencias y estado actual.
 * 
 * <<fue hecha por Ruben José Quintero Carrillo>>
 */
public class Inventario {
    private String idInventario; 
    private String nombre;       
    private String categoria;    
    private int cantidad;        
    private String estado;   
    
    /*
     * Constructor vacío por defecto de la clase Inventario
     */
    public Inventario() {}

    /*
     * Constructor que inicializa el inventario con todos sus atributos correspondientes
     */
    public Inventario(String idInventario, String nombre, String categoria, int cantidad, String estado) {
        this.idInventario = idInventario;
        this.nombre = nombre;
        this.categoria = categoria;
        this.cantidad = cantidad;
        this.estado = estado;
    }

    /* Obtiene o establece el identificador único del inventario */
    public String getIdInventario() { return idInventario; }
    public void setIdInventario(String idInventario) { this.idInventario = idInventario; }

    /* Obtiene o establece el nombre del artículo */
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    /* Obtiene o establece la categoría a la que pertenece el artículo */
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    /* Obtiene o establece la cantidad disponible en existencia*/
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    /* Obtiene o establece el estado operativo o condición del artículo */
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}