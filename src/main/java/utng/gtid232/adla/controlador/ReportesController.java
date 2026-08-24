package utng.gtid232.adla.controlador;

import utng.gtid232.adla.App;
import utng.gtid232.adla.dao.ReporteDAO;
import utng.gtid232.adla.modelo.Reporte;
import utng.gtid232.adla.modelo.SesionUsuario;
import utng.gtid232.adla.util.GeneradorExcel;

import javafx.collections.FXCollections;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.List;

/**
 * Controlador encargado de gestionar el módulo de reportes del sistema,
 * permitiendo visualizar el historial de actividades recientes con hora y condición,
 * y exportar información detallada de inventario y préstamos en formato Excel (.xlsx).
 * 
 * <<Fue hecha por Omar Enrique Cano Gómez>>
 */
public class ReportesController {

    @FXML private TableView<Reporte> tblReportes;
    @FXML private TableColumn<Reporte, String> colReferenciaId;
    @FXML private TableColumn<Reporte, String> colDetalleActividad;
    @FXML private TableColumn<Reporte, String> colFechaRegistro;
    @FXML private TableColumn<Reporte, String> colHora;
    @FXML private TableColumn<Reporte, String> colCondicion;
    @FXML private TableColumn<Reporte, String> colResponsable;

    private final ReporteDAO reporteDAO = new ReporteDAO();

    /**
     * Inicializa los componentes de la tabla, aplica el coloreado CSS dinámico
     * a la columna Condición y carga el historial de actividades del sistema.
     */
    @FXML
    public void initialize() {
        if (colReferenciaId != null) colReferenciaId.setCellValueFactory(new PropertyValueFactory<>("referenciaId"));
        if (colDetalleActividad != null) colDetalleActividad.setCellValueFactory(new PropertyValueFactory<>("detalleActividad"));
        if (colFechaRegistro != null) colFechaRegistro.setCellValueFactory(new PropertyValueFactory<>("fechaRegistro"));
        
        if (colHora != null) {
            colHora.setCellValueFactory(new PropertyValueFactory<>("hora"));
        }
        
        if (colCondicion != null) {
            colCondicion.setCellValueFactory(new PropertyValueFactory<>("condicion"));
            
            // Renderizador personalizado para asignar clases CSS según el valor de la condición
            colCondicion.setCellFactory(column -> new TableCell<Reporte, String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);

                    // Limpieza de estilos asignados en celdas recicladas por TableView
                    getStyleClass().removeAll("condicion-disponible", "condicion-prestado", "condicion-mantenimiento", "condicion-baja");

                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(item);

                        // Asignación de la clase CSS de acuerdo al estado
                        String estado = item.toLowerCase();
                        if (estado.contains("disponible") || estado.contains("activo")) {
                            getStyleClass().add("condicion-disponible");
                        } else if (estado.contains("prest") || estado.contains("ocupado")) {
                            getStyleClass().add("condicion-prestado");
                        } else if (estado.contains("mant") || estado.contains("reparacion")) {
                            getStyleClass().add("condicion-mantenimiento");
                        } else if (estado.contains("baja") || estado.contains("dañado")) {
                            getStyleClass().add("condicion-baja");
                        }
                    }
                }
            });
        }
        
        if (colResponsable != null) colResponsable.setCellValueFactory(new PropertyValueFactory<>("responsable"));
        
        if (tblReportes != null) {
            tblReportes.setItems(FXCollections.observableArrayList(reporteDAO.obtenerReportesActividad()));
            // Ajusta proporcionalmente las columnas para cubrir el ancho de la tabla
            tblReportes.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        }
    }

    /**
     * Obtiene los datos de inventario y procesa su exportación a un archivo Excel.
     */
    @FXML
    private void exportarInventario() {
        List<Reporte> datos = reporteDAO.obtenerInventarioParaReporte();
        procesarExportacion(datos, "Reporte_Inventario", 1);
    }

    /**
     * Obtiene los datos de préstamos y procesa su exportación a un archivo Excel.
     */
    @FXML
    private void exportarPrestamos() {
        List<Reporte> datos = reporteDAO.obtenerPrestamosParaReporte();
        procesarExportacion(datos, "Reporte_Prestamos", 2);
    }

    /**
     * Abre un selector de archivos y genera el documento Excel con los datos proporcionados.
     * @param tipoExportacion 1 = Inventario, 2 = Préstamos
     */
    private void procesarExportacion(List<Reporte> datos, String nombre, int tipoExportacion) {
        if (datos == null || datos.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "No hay datos para exportar.");
            return;
        }

        FileChooser fc = new FileChooser();
        fc.setInitialFileName(nombre + ".xlsx");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Excel (*.xlsx)", "*.xlsx"));
        File archivo = fc.showSaveDialog(tblReportes.getScene().getWindow());

        if (archivo != null) {
            try {
                if (tipoExportacion == 1) {
                    GeneradorExcel.exportarInventario(datos, archivo.getAbsolutePath());
                } else if (tipoExportacion == 2) {
                    GeneradorExcel.exportarPrestamos(datos, archivo.getAbsolutePath());
                }
                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Exportado con éxito a Excel.");
            } catch (Exception e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", "Error al generar Excel: " + e.getMessage());
            }
        }
    }

    /* MÉTODOS DE NAVEGACIÓN Y EVENTOS DE INTERFAZ */

    @FXML public void irAInicio(Event e) { irAInicio(); }
    @FXML public void irAInventario(Event e) { irAInventario(); }
    @FXML public void irAPrestamos(Event e) { irAPrestamos(); }
    @FXML public void irAReportes(Event e) { irAReportes(); }
    @FXML public void irAUsuarios(Event e) { irAUsuarios(); }
    @FXML public void irAGestionAmbiental(Event e) { irAGestionAmbiental(); }
    @FXML public void cerrarSesion(Event e) { cerrarSesion(); }

    @FXML public void irAInicio() { cambiarPantalla("Inicio"); }
    @FXML public void irAInventario() { cambiarPantalla("Inventario"); }
    @FXML public void irAPrestamos() { cambiarPantalla("Prestamos"); }
    @FXML public void irAReportes() { cambiarPantalla("Reportes"); }

    /**
     * Valida los permisos de administrador antes de permitir el acceso al módulo de usuarios.
     */
    @FXML
    public void irAUsuarios() { 
        String rol = SesionUsuario.rolActual != null ? SesionUsuario.rolActual.trim() : "";
        if ("Administrador".equalsIgnoreCase(rol)) {
            cambiarPantalla("Usuario");
        } else {
            mostrarAlerta(Alert.AlertType.ERROR, "Acceso Denegado", "No tienes permisos.");
        }
    }

    /**
     * Valida los permisos de administrador antes de navegar al módulo de Gestión Ambiental.
     */
    @FXML
    public void irAGestionAmbiental() {
        String rol = SesionUsuario.rolActual != null ? SesionUsuario.rolActual.trim() : "";
        if ("Administrador".equalsIgnoreCase(rol)) {
            cambiarPantalla("GestionAmbiental");
        } else {
            mostrarAlerta(Alert.AlertType.ERROR, "Acceso Denegado", "Solo el administrador puede acceder a Gestión Ambiental.");
        }
    }

    /**
     * Finaliza la sesión actual del usuario y regresa a la pantalla de inicio de sesión.
     */
    @FXML
    public void cerrarSesion() {
        SesionUsuario.rolActual = null;
        cambiarPantalla("InicioSesion");
    }

    /**
     * Método auxiliar para realizar la transición entre las diferentes vistas FXML.
     */
    private void cambiarPantalla(String fxml) {
        try { 
            App.setRoot(fxml); 
        } catch (Exception e) { 
            e.printStackTrace(); 
        }
    }

    /**
     * Muestra una ventana emergente de alerta con los datos especificados.
     */
    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}