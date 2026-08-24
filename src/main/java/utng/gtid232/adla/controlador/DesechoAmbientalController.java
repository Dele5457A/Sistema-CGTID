package utng.gtid232.adla.controlador;

import utng.gtid232.adla.App;
import utng.gtid232.adla.dao.DesechoAmbientalDAO;
import utng.gtid232.adla.modelo.DesechoAmbiental;
import utng.gtid232.adla.modelo.Reporte;
import utng.gtid232.adla.modelo.SesionUsuario;
import utng.gtid232.adla.util.GeneradorExcel;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

/**
 * Controlador encargado de gestionar el módulo de desecho ambiental y el kardex ecológico del sistema,
 * permitiendo registrar acciones de baja, reciclaje o confinamiento, control de pesos y exportación de reportes.
 * 
 * <<Fue hecha por Omar Enrique Cano Gómez>>
 */
public class DesechoAmbientalController {

    // Componentes FXML
    @FXML private TextField txtCodigoEquipo;
    @FXML private TextField txtNombreEquipo;
    @FXML private ChoiceBox<String> cbTipoAccion;
    @FXML private Spinner<Double> spCantidadKg;
    @FXML private TextArea txtObservaciones;

    // Tabla e Historial
    @FXML private TableView<DesechoAmbiental> tblKardexAmbiental;
    @FXML private TableColumn<DesechoAmbiental, Integer> colIdMovimiento;
    @FXML private TableColumn<DesechoAmbiental, String> colCodigoTabla;
    @FXML private TableColumn<DesechoAmbiental, String> colNombreTabla;
    @FXML private TableColumn<DesechoAmbiental, String> colTipoTabla;
    @FXML private TableColumn<DesechoAmbiental, Double> colCantidadTabla;
    @FXML private TableColumn<DesechoAmbiental, String> colObservacionesTabla;
    @FXML private TableColumn<DesechoAmbiental, Date> colFechaTabla;
    @FXML private TableColumn<DesechoAmbiental, String> colUsuarioTabla;

    private ObservableList<DesechoAmbiental> listaDesechos;
    private final DesechoAmbientalDAO dao = new DesechoAmbientalDAO();
    private DesechoAmbiental registroSeleccionado;
    private String estadoActualEquipo = ""; 

    @FXML
    public void initialize() {
        listaDesechos = FXCollections.observableArrayList();

        // Opciones del ChoiceBox
        if (cbTipoAccion != null && cbTipoAccion.getItems().isEmpty()) {
            cbTipoAccion.setItems(FXCollections.observableArrayList(
                "Baja Definitiva (Daño)",
                "Reciclaje de Componentes",
                "Envío a Confinamiento"
            ));
        }

        // Configuración de Spinner numérico
        if (spCantidadKg != null) {
            SpinnerValueFactory<Double> valueFactory = 
                new SpinnerValueFactory.DoubleSpinnerValueFactory(0.0, 1000.0, 0.0, 0.1);
            spCantidadKg.setValueFactory(valueFactory);
        }

        // Mapeo de columnas TableView con atributos del POJO
        if (tblKardexAmbiental != null) {
            tblKardexAmbiental.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

            if (colIdMovimiento != null) colIdMovimiento.setCellValueFactory(new PropertyValueFactory<>("idMovimiento"));
            if (colCodigoTabla != null) colCodigoTabla.setCellValueFactory(new PropertyValueFactory<>("idMaterial"));
            if (colNombreTabla != null) colNombreTabla.setCellValueFactory(new PropertyValueFactory<>("nombreEquipo"));
            if (colTipoTabla != null) colTipoTabla.setCellValueFactory(new PropertyValueFactory<>("tipoAccion"));
            if (colCantidadTabla != null) colCantidadTabla.setCellValueFactory(new PropertyValueFactory<>("cantidadKg"));
            if (colObservacionesTabla != null) colObservacionesTabla.setCellValueFactory(new PropertyValueFactory<>("observaciones"));
            if (colFechaTabla != null) colFechaTabla.setCellValueFactory(new PropertyValueFactory<>("fechaRegistro"));
            if (colUsuarioTabla != null) colUsuarioTabla.setCellValueFactory(new PropertyValueFactory<>("categoriaConsumible"));

            // Listener de selección para rellenar campos
            tblKardexAmbiental.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
                if (newSel != null) {
                    registroSeleccionado = newSel;
                    if (txtCodigoEquipo != null) txtCodigoEquipo.setText(newSel.getIdMaterial());
                    if (txtNombreEquipo != null) txtNombreEquipo.setText(newSel.getNombreEquipo());
                    if (cbTipoAccion != null) cbTipoAccion.setValue(newSel.getTipoAccion());
                    if (spCantidadKg != null && spCantidadKg.getValueFactory() != null) {
                        spCantidadKg.getValueFactory().setValue(newSel.getCantidadKg());
                    }
                    if (txtObservaciones != null) txtObservaciones.setText(newSel.getObservaciones());
                }
            });
        }

        cargarTabla();
    }

    private void cargarTabla() {
        listaDesechos.clear();
        List<DesechoAmbiental> listaConsulta = dao.listarHistorialKardex();
        
        if (listaConsulta != null && !listaConsulta.isEmpty()) {
            listaDesechos.addAll(listaConsulta);
        }
        
        if (tblKardexAmbiental != null) {
            tblKardexAmbiental.setItems(listaDesechos);
            tblKardexAmbiental.refresh();
        }
    }

    @FXML
    private void buscarEquipo() {
        String codigo = txtCodigoEquipo != null ? txtCodigoEquipo.getText().trim() : "";
        if (!codigo.isEmpty()) {
            DesechoAmbiental equipoEncontrado = dao.buscarEquipoPorCodigo(codigo);
            if (equipoEncontrado != null) {
                txtNombreEquipo.setText(equipoEncontrado.getNombreEquipo());
                estadoActualEquipo = equipoEncontrado.getEstadoMaterial();
            } else {
                mostrarAlerta(Alert.AlertType.WARNING, "Equipo no encontrado", "No existe un material registrado con el código: " + codigo);
                txtNombreEquipo.clear();
                estadoActualEquipo = "";
            }
        } else {
            mostrarAlerta(Alert.AlertType.WARNING, "Campo Vacío", "Ingresa un código de equipo para buscar.");
        }
    }

    @FXML
    private void registrarDesecho() {
        String codigo = txtCodigoEquipo != null ? txtCodigoEquipo.getText().trim() : "";
        String tipoAccion = cbTipoAccion != null ? cbTipoAccion.getValue() : null;
        Double cantidad = (spCantidadKg != null && spCantidadKg.getValue() != null) ? spCantidadKg.getValue() : 0.0;
        String observaciones = txtObservaciones != null ? txtObservaciones.getText().trim() : "";

        if (codigo.isEmpty() || tipoAccion == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campos Incompletos", "Ingresa el código del equipo y selecciona un tipo de acción.");
            return;
        }

        if (estadoActualEquipo.isEmpty()) {
            DesechoAmbiental equipo = dao.buscarEquipoPorCodigo(codigo);
            if (equipo != null) {
                txtNombreEquipo.setText(equipo.getNombreEquipo());
                estadoActualEquipo = equipo.getEstadoMaterial();
            } else {
                mostrarAlerta(Alert.AlertType.WARNING, "Equipo No Valido", "El código ingresado no existe en el inventario.");
                return;
            }
        }

        if (!"Baja".equalsIgnoreCase(estadoActualEquipo.trim())) {
            mostrarAlerta(Alert.AlertType.WARNING, "Operación No Permitida", 
                "El equipo está en estado: '" + estadoActualEquipo + "'.\n" +
                "Solo se pueden desechar equipos marcados como 'Baja' en el inventario.");
            return;
        }

        DesechoAmbiental nuevo = new DesechoAmbiental();
        nuevo.setIdMaterial(codigo);
        nuevo.setTipoAccion(tipoAccion);
        nuevo.setCantidadKg(cantidad);
        nuevo.setObservaciones(observaciones);
        nuevo.setIdUsuario(dao.obtenerOcrearUsuarioValido());

        if (dao.registrarDesecho(nuevo)) {
            cargarTabla();
            limpiarFormulario();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Desecho ambiental registrado correctamente.");
        } else {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo registrar el desecho ambiental en la base de datos.");
        }
    }

    @FXML
    private void modificarDesecho() {
        if (registroSeleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin Selección", "Selecciona una fila de la tabla para modificar.");
            return;
        }

        String tipoAccion = cbTipoAccion != null ? cbTipoAccion.getValue() : null;
        Double cantidad = (spCantidadKg != null && spCantidadKg.getValue() != null) ? spCantidadKg.getValue() : 0.0;
        String observaciones = txtObservaciones != null ? txtObservaciones.getText().trim() : "";

        if (tipoAccion == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campos Incompletos", "Selecciona un tipo de acción válido.");
            return;
        }

        registroSeleccionado.setTipoAccion(tipoAccion);
        registroSeleccionado.setCantidadKg(cantidad);
        registroSeleccionado.setObservaciones(observaciones);

        if (dao.modificarDesecho(registroSeleccionado)) {
            cargarTabla();
            limpiarFormulario();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Registro modificado correctamente.");
        } else {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo actualizar el registro.");
        }
    }

    // --- MÉTODO GENERAR REPORTE CORREGIDO USANDO GENERADOREXCEL ---
    @FXML
    private void generarReporte() {
        if (listaDesechos.isEmpty()) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Tabla Vacía", "No hay registros en el Kardex para exportar a Excel.");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Guardar Reporte Excel");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivos Excel (*.xlsx)", "*.xlsx"));
        fileChooser.setInitialFileName("Reporte_Kardex_Ambiental.xlsx");

        File file = fileChooser.showSaveDialog(tblKardexAmbiental.getScene().getWindow());

        if (file != null) {
            try {
                // Convertir la lista de DesechoAmbiental a la lista de Reporte esperada por GeneradorExcel
                List<Reporte> listaReporte = new ArrayList<>();
                for (DesechoAmbiental d : listaDesechos) {
                    Reporte r = new Reporte();
                    r.setIdMovimiento(d.getIdMovimiento());
                    r.setCodigoEquipo(d.getIdMaterial());
                    r.setNombreEquipo(d.getNombreEquipo());
                    r.setAccion(d.getTipoAccion());
                    r.setCantidadKg(d.getCantidadKg());
                    r.setObservaciones(d.getObservaciones());
                    r.setFechaRegistro(d.getFechaRegistro() != null ? d.getFechaRegistro().toString() : "");
                    r.setTipoConsumible(d.getCategoriaConsumible());
                    listaReporte.add(r);
                }

                // Invocar GeneradorExcel con la palabra clave "ambiente"
                GeneradorExcel.exportarARuta(listaReporte, "MOVIMIENTOS AMBIENTALES", file.getAbsolutePath());
                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Reporte Excel generado correctamente.");

            } catch (Exception e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", "Ocurrió un error al exportar el archivo: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void limpiarFormulario() {
        registroSeleccionado = null;
        estadoActualEquipo = "";
        if (txtCodigoEquipo != null) txtCodigoEquipo.clear();
        if (txtNombreEquipo != null) txtNombreEquipo.clear();
        if (txtObservaciones != null) txtObservaciones.clear();
        if (cbTipoAccion != null) cbTipoAccion.getSelectionModel().clearSelection();
        if (spCantidadKg != null && spCantidadKg.getValueFactory() != null) {
            spCantidadKg.getValueFactory().setValue(0.0);
        }
        if (tblKardexAmbiental != null) {
            tblKardexAmbiental.getSelectionModel().clearSelection();
        }
    }

    /* MÉTODOS DE NAVEGACIÓN */

    @FXML public void irAInicio(Event e) { irAInicio(); }
    @FXML public void irAInventario(Event e) { irAInventario(); }
    @FXML public void irAPrestamos(Event e) { irAPrestamos(); }
    @FXML public void irAReportes(Event e) { irAReportes(); }
    @FXML public void irAUsuarios(Event e) { irAUsuarios(); }
    @FXML public void cerrarSesion(Event e) { cerrarSesion(); }

    @FXML public void irAInicio() { cambiarPantalla("Inicio"); }
    @FXML public void irAInventario() { cambiarPantalla("Inventario"); }
    @FXML public void irAPrestamos() { cambiarPantalla("Prestamos"); }

    @FXML
    public void irAReportes() {
        String rol = SesionUsuario.rolActual != null ? SesionUsuario.rolActual.trim() : "";
        if ("Administrador".equalsIgnoreCase(rol)) {
            cambiarPantalla("Reportes");
        } else {
            mostrarAlerta(Alert.AlertType.ERROR, "Acceso Denegado", "Sección exclusiva para Administradores.");
        }
    }

    @FXML
    public void irAUsuarios() {
        String rol = SesionUsuario.rolActual != null ? SesionUsuario.rolActual.trim() : "";
        if ("Administrador".equalsIgnoreCase(rol)) {
            cambiarPantalla("Usuario");
        } else {
            mostrarAlerta(Alert.AlertType.ERROR, "Acceso Denegado", "Sección exclusiva para Administradores.");
        }
    }

    @FXML
    public void cerrarSesion() {
        SesionUsuario.rolActual = null;
        cambiarPantalla("InicioSesion");
    }

    private void cambiarPantalla(String fxml) {
        try {
            App.setRoot(fxml);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}