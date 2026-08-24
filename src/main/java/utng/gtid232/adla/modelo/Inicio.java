package utng.gtid232.adla.modelo;

/**
 * Clase modelo que representa las métricas o resumen general del sistema ADLA
 * para la vista principal, incluyendo totales de equipos, préstamos activos y stock mínimo.
 * 
 * <<fue hecha por Ruben José Quintero Carrillo>>
 */
public class Inicio {
    private int totalEquipos;
    private int prestamosActivos;
    private int stockMinimo; 

    /*
     * Constructor que inicializa las métricas principales del tablero de inicio
     */
    public Inicio(int totalEquipos, int prestamosActivos, int stockMinimo) {
        this.totalEquipos = totalEquipos;
        this.prestamosActivos = prestamosActivos;
        this.stockMinimo = stockMinimo;
    }

   /* Obtiene el total de equipos registrados */
    public int getTotalEquipos() { return totalEquipos; }
    /* Obtiene la cantidad de préstamos activos actualmente */
    public int getPrestamosActivos() { return prestamosActivos; }
    /* Obtiene la cantidad de elementos que se encuentran en stock mínimo */
    public int getStockMinimo() { return stockMinimo; }
}