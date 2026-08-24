package utng.gtid232.adla.controlador;

/* 
 * <<Fue hecha por Ángel Daniel Landeros Arredondo>>
 * Esta clase sirve para gestionar el módulo de préstamos del sistema,
 * permitiendo registrar, actualizar, consultar y eliminar préstamos de equipos o materiales,
 * así como controlar la devolución, el stock y la navegación general.
 */

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import utng.gtid232.adla.App;
import utng.gtid232.adla.conexion.ConexionBD;
import utng.gtid232.adla.dao.InventarioDAO;
import utng.gtid232.adla.dao.PrestamoDAO;
import utng.gtid232.adla.modelo.Prestamo;
import utng.gtid232.adla.modelo.SesionUsuario;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;

public class PrestamosController {

    /* Elementos gráficos de entrada, selección y contenedores del formulario de préstamos */
    @FXML private TextField txtIdPrestamo;
    @FXML private TextField txtSolicitante;          
    @FXML private TextField txtEquipo; 
    @FXML private TextField txtEquipoNombre; 
    @FXML private DatePicker dpFechaSalida;     
    @FXML private DatePicker dpFechaDevolucion;      
    @FXML private ChoiceBox<String> cbEstadoPrestamo;
    @FXML private ChoiceBox<String> cbCondicion;
    @FXML private Spinner<Integer> spnCantidad; 
    @FXML private HBox menuUsuarios;

    /* Componentes para desplegar y enlazar los datos tabulares de los préstamos */
    @FXML private TableView<Prestamo> tblPrestamos;
    @FXML private TableColumn<Prestamo, String> colIdPrestamo; 
    @FXML private TableColumn<Prestamo, String> colEquipo;
    @FXML private TableColumn<Prestamo, String> colSolicitante;     
    @FXML private TableColumn<Prestamo, String> colFechaSalida;
    @FXML private TableColumn<Prestamo, String> colFechaDevolucion;
    @FXML private TableColumn<Prestamo, String> colEstadoPrestamo;
    @FXML private TableColumn<Prestamo, String> colCondicion;
    @FXML private TableColumn<Prestamo, Integer> colCantidad;

    /* Objetos y variables de apoyo lógico para la gestión de datos */
    private final PrestamoDAO prestamoDAO = new PrestamoDAO();
    private final InventarioDAO inventarioDAO = new InventarioDAO();
    private final ObservableList<Prestamo> listaTabla = FXCollections.observableArrayList();
    private Prestamo itemSeleccionado;

    /* 
     * Método inicial que se ejecuta al cargar la vista para configurar celdas, 
     * valores por defecto, oyentes de selección y comportamiento de los campos.
     */
    @FXML
    public void initialize() {
        if (spnCantidad != null) {
            spnCantidad.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 1));
            spnCantidad.setEditable(true);
        }

        if (colIdPrestamo != null) colIdPrestamo.setCellValueFactory(new PropertyValueFactory<>("idPrestamo"));
        
        if (colEquipo != null) {
            colEquipo.setCellValueFactory(cellData -> {
                String idMaterial = cellData.getValue().getIdMaterial();
                String nombreMaterial = inventarioDAO.obtenerNombrePorId(idMaterial);
                return new SimpleStringProperty(nombreMaterial != null ? nombreMaterial : idMaterial);
            });
        }

        if (colSolicitante != null) colSolicitante.setCellValueFactory(new PropertyValueFactory<>("usuario"));
        if (colFechaSalida != null) colFechaSalida.setCellValueFactory(new PropertyValueFactory<>("fechaPrestamo"));
        if (colFechaDevolucion != null) colFechaDevolucion.setCellValueFactory(new PropertyValueFactory<>("fechaDevolucion"));
        if (colEstadoPrestamo != null) colEstadoPrestamo.setCellValueFactory(new PropertyValueFactory<>("estado"));
        if (colCondicion != null) colCondicion.setCellValueFactory(new PropertyValueFactory<>("condicionDevolucion"));
        if (colCantidad != null) colCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));

        if (cbEstadoPrestamo != null) {
            cbEstadoPrestamo.getItems().setAll("Activo", "Devuelto");
            cbEstadoPrestamo.setValue("Activo");
        }

        if (cbCondicion != null) {
            cbCondicion.getItems().setAll("Bueno", "Dañado", "Inservible");
            cbCondicion.setValue(null);
            cbCondicion.setDisable(true);
        }

        if (cbEstadoPrestamo != null && cbCondicion != null) {
            cbEstadoPrestamo.valueProperty().addListener((obs, viejo, nuevoValor) -> {
                if ("Devuelto".equalsIgnoreCase(nuevoValor)) {
                    cbCondicion.setDisable(false);
                    if (cbCondicion.getValue() == null) {
                        cbCondicion.setValue("Bueno");
                    }
                } else {
                    cbCondicion.setValue(null);
                    cbCondicion.setDisable(true);
                }
            });
        }

        if (txtEquipo != null) {
            txtEquipo.focusedProperty().addListener((observable, oldValue, newValue) -> {
                if (!newValue) { 
                    buscarNombreEquipo();
                }
            });
        }

        if (tblPrestamos != null) {
            tblPrestamos.getSelectionModel().selectedItemProperty().addListener(
                (obs, viejo, nuevo) -> {
                    itemSeleccionado = nuevo;
                    if (nuevo != null) cargarCamposDesdeSeleccion();
                }
            );
            tblPrestamos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        }

        cargarDatos();
    }

    /* 
     * Método auxiliar interno para buscar y autocompletar el nombre del equipo 
     * en base al código ingresado en el campo de texto correspondiente.
     */
    private void buscarNombreEquipo() {
        String codigo = txtEquipo.getText().trim();
        if (!codigo.isEmpty()) {
            String nombreMat = inventarioDAO.obtenerNombrePorId(codigo);
            if (nombreMat != null) {
                if (txtEquipoNombre != null) txtEquipoNombre.setText(nombreMat);
            } else {
                if (txtEquipoNombre != null) txtEquipoNombre.clear();
                mostrarAlerta("Aviso", "El código de equipo/material no existe en el inventario.", AlertType.WARNING);
            }
        }
    }

    /* 
     * Método auxiliar interno para consultar la base de datos y actualizar 
     * los registros mostrados en la tabla de préstamos.
     */
    private void cargarDatos() {
        if (tblPrestamos != null) {
            listaTabla.clear();
            listaTabla.addAll(prestamoDAO.obtenerTodos());
            tblPrestamos.setItems(listaTabla);
        }
    }

    /* 
     * Método auxiliar interno para transferir la información del préstamo seleccionado 
     * en la tabla hacia los campos del formulario para su visualización o edición.
     */
    private void cargarCamposDesdeSeleccion() {
        if (itemSeleccionado == null) return;

        if (txtIdPrestamo != null) txtIdPrestamo.setText(itemSeleccionado.getIdPrestamo());
        if (txtSolicitante != null) txtSolicitante.setText(itemSeleccionado.getUsuario());
        if (txtEquipo != null) txtEquipo.setText(itemSeleccionado.getIdMaterial());
        
        if (txtEquipoNombre != null) {
            String nombreMat = inventarioDAO.obtenerNombrePorId(itemSeleccionado.getIdMaterial());
            txtEquipoNombre.setText(nombreMat != null ? nombreMat : "");
        }

        if (dpFechaSalida != null) dpFechaSalida.setValue(itemSeleccionado.getFechaPrestamo());
        if (dpFechaDevolucion != null) dpFechaDevolucion.setValue(itemSeleccionado.getFechaDevolucion());
        if (cbEstadoPrestamo != null) cbEstadoPrestamo.setValue(itemSeleccionado.getEstado());

        boolean esDevuelto = "Devuelto".equalsIgnoreCase(itemSeleccionado.getEstado());
        if (cbCondicion != null) {
            cbCondicion.setDisable(!esDevuelto);
            if (esDevuelto) {
                String condicionGuardada = itemSeleccionado.getCondicionDevolucion();
                cbCondicion.setValue(condicionGuardada != null && !condicionGuardada.trim().isEmpty() ? condicionGuardada : "Bueno");
            } else {
                cbCondicion.setValue(null);
            }
        }
        
        if (spnCantidad != null && spnCantidad.getValueFactory() != null) {
            spnCantidad.getValueFactory().setValue(itemSeleccionado.getCantidad());
        }

        if (txtIdPrestamo != null) txtIdPrestamo.setEditable(false);
        if (txtEquipo != null) txtEquipo.setEditable(false);
    }

    /* 
     * Sirve para validar existencias, estados del equipo y registrar un nuevo préstamo 
     * actualizando de forma concurrente el stock en el inventario.
     */
    @FXML
    private void registrarPrestamo() {
        if (!validarFormulario()) return;

        String idMat = txtEquipo.getText().trim();
        String estadoEquipo = inventarioDAO.obtenerEstadoPorId(idMat);

        if ("Mantenimiento".equalsIgnoreCase(estadoEquipo)) {
            mostrarAlerta("Equipo en Mantenimiento", "No se puede realizar el préstamo: El equipo está en mantenimiento.", AlertType.WARNING);
            return;
        }

        if ("Baja".equalsIgnoreCase(estadoEquipo)) {
            mostrarAlerta("Equipo Dado de Baja", "No se puede realizar el préstamo: El equipo ha sido dado de baja.", AlertType.WARNING);
            return;
        }

        int cantidadSolicitada = (spnCantidad != null && spnCantidad.getValue() != null) ? spnCantidad.getValue() : 1;
        boolean seCreaComoDevuelto = "Devuelto".equalsIgnoreCase(cbEstadoPrestamo.getValue());

        if (!seCreaComoDevuelto) {
            int stockDisponible = inventarioDAO.obtenerCantidadActual(idMat);
            if (stockDisponible <= 0) {
                mostrarAlerta("Stock Agotado", "Este producto tiene 0 existencias disponibles.", AlertType.WARNING);
                return;
            }
            if (cantidadSolicitada > stockDisponible) {
                mostrarAlerta("Stock Insuficiente", "Solo quedan " + stockDisponible + " unidades disponibles.", AlertType.WARNING);
                return;
            }
        }

        Prestamo p = new Prestamo();
        p.setIdPrestamo(txtIdPrestamo.getText().trim());
        p.setUsuario(txtSolicitante.getText().trim());
        p.setIdMaterial(idMat);
        p.setCantidad(cantidadSolicitada); 
        p.setFechaPrestamo(dpFechaSalida.getValue());

        LocalDate fechaDevolucion = (dpFechaDevolucion != null) ? dpFechaDevolucion.getValue() : null;
        if (seCreaComoDevuelto && fechaDevolucion == null) {
            fechaDevolucion = LocalDate.now();
        }
        p.setFechaDevolucion(fechaDevolucion);
        p.setEstado(cbEstadoPrestamo.getValue());

        String condicionInicial = (cbCondicion != null && seCreaComoDevuelto) ? cbCondicion.getValue() : null;
        p.setCondicionDevolucion(condicionInicial);

        if (prestamoDAO.insertar(p)) {
            if (!seCreaComoDevuelto) {
                modificarStockInventario(idMat, -cantidadSolicitada);
            } else {
                ajustarInventarioPorCondicion(idMat, condicionInicial);
            }

            mostrarAlerta("Éxito", "Préstamo registrado correctamente.", AlertType.INFORMATION);
            limpiarFormulario();
            cargarDatos();
        } else {
            mostrarAlerta("Error", "No se pudo registrar. Verifica que el ID no esté duplicado y que el equipo exista.", AlertType.ERROR);
        }
    }

    /* 
     * Sirve para actualizar los datos de un préstamo seleccionado y recalcular 
     * el impacto en las cantidades y estados del inventario.
     */
    @FXML
    private void editarPrestamo() {
        if (itemSeleccionado == null) {
            mostrarAlerta("Advertencia", "Selecciona un préstamo de la tabla para editar.", AlertType.WARNING);
            return;
        }

        String estadoAnterior = itemSeleccionado.getEstado();
        int cantidadAnterior = itemSeleccionado.getCantidad();
        String idMaterial = itemSeleccionado.getIdMaterial();

        int cantidadNueva = (spnCantidad != null && spnCantidad.getValue() != null) ? spnCantidad.getValue() : 1;
        String nuevoEstado = (cbEstadoPrestamo != null) ? cbEstadoPrestamo.getValue() : estadoAnterior;

        if (txtSolicitante != null) itemSeleccionado.setUsuario(txtSolicitante.getText().trim());
        if (dpFechaSalida != null) itemSeleccionado.setFechaPrestamo(dpFechaSalida.getValue());

        if ("Devuelto".equalsIgnoreCase(nuevoEstado) && (dpFechaDevolucion == null || dpFechaDevolucion.getValue() == null)) {
            LocalDate hoy = LocalDate.now();
            if (dpFechaDevolucion != null) dpFechaDevolucion.setValue(hoy);
            itemSeleccionado.setFechaDevolucion(hoy);
        } else if (dpFechaDevolucion != null) {
            itemSeleccionado.setFechaDevolucion(dpFechaDevolucion.getValue());
        }

        itemSeleccionado.setCantidad(cantidadNueva);
        itemSeleccionado.setEstado(nuevoEstado);

        String condicionSeleccionada = (cbCondicion != null) ? cbCondicion.getValue() : null;
        boolean esDevuelto = "Devuelto".equalsIgnoreCase(nuevoEstado);
        itemSeleccionado.setCondicionDevolucion(esDevuelto ? condicionSeleccionada : null);

        if (prestamoDAO.actualizar(itemSeleccionado)) {
            ajustarInventarioPorCambio(idMaterial, estadoAnterior, nuevoEstado, cantidadAnterior, cantidadNueva);

            if (esDevuelto) {
                ajustarInventarioPorCondicion(idMaterial, condicionSeleccionada);
            }

            mostrarAlerta("Éxito", "Préstamo actualizado correctamente.", AlertType.INFORMATION);
            limpiarFormulario();
            cargarDatos();
        } else {
            mostrarAlerta("Error", "No se pudo actualizar el préstamo.", AlertType.ERROR);
        }
    }

    /* 
     * Sirve para eliminar un préstamo registrado y reponer las existencias 
     * en el inventario si el préstamo se encontraba activo.
     */
    @FXML
    private void eliminarPrestamo() {
        if (itemSeleccionado == null) {
            mostrarAlerta("Advertencia", "Selecciona un préstamo de la tabla para eliminar.", AlertType.WARNING);
            return;
        }

        boolean esConsumible = inventarioDAO.esConsumible(itemSeleccionado.getIdMaterial());
        if ("Activo".equalsIgnoreCase(itemSeleccionado.getEstado()) && !esConsumible) {
            modificarStockInventario(itemSeleccionado.getIdMaterial(), itemSeleccionado.getCantidad());
        }

        if (prestamoDAO.eliminar(itemSeleccionado.getIdPrestamo())) {
            mostrarAlerta("Éxito", "Préstamo eliminado y stock ajustado.", AlertType.INFORMATION);
            limpiarFormulario();
            cargarDatos();
        } else {
            mostrarAlerta("Error", "No se pudo eliminar el préstamo.", AlertType.ERROR);
        }
    }

    /* 
     * Método auxiliar interno para validar campos obligatorios del formulario de préstamos.
     */
    private boolean validarFormulario() {
        if (txtIdPrestamo == null || txtIdPrestamo.getText().trim().isEmpty()) {
            mostrarAlerta("Campo Requerido", "Falta ingresar el ID del préstamo.", AlertType.WARNING);
            return false;
        }
        if (txtSolicitante == null || txtSolicitante.getText().trim().isEmpty()) {
            mostrarAlerta("Campo Requerido", "Falta ingresar el nombre del solicitante.", AlertType.WARNING);
            return false;
        }
        if (txtEquipo == null || txtEquipo.getText().trim().isEmpty()) {
            mostrarAlerta("Campo Requerido", "Falta ingresar el código del equipo.", AlertType.WARNING);
            return false;
        }
        if (dpFechaSalida == null || dpFechaSalida.getValue() == null) {
            mostrarAlerta("Campo Requerido", "Falta seleccionar la fecha de salida.", AlertType.WARNING);
            return false;
        }
        if (cbEstadoPrestamo == null || cbEstadoPrestamo.getValue() == null) {
            mostrarAlerta("Campo Requerido", "Falta seleccionar el estado del préstamo.", AlertType.WARNING);
            return false;
        }
        return true;
    }

    /* 
     * Método auxiliar interno para ajustar el inventario validando si el elemento es o no consumible.
     */
    private void ajustarInventarioPorCambio(String idMaterial, String estadoAnterior, String estadoNuevo, int cantAnterior, int cantNueva) {
        if (idMaterial == null) return;

        boolean esConsumible = inventarioDAO.esConsumible(idMaterial);

        if ("Activo".equalsIgnoreCase(estadoAnterior) && "Devuelto".equalsIgnoreCase(estadoNuevo)) {
            if (!esConsumible) {
                modificarStockInventario(idMaterial, cantAnterior);
            }
        } else if ("Devuelto".equalsIgnoreCase(estadoAnterior) && "Activo".equalsIgnoreCase(estadoNuevo)) {
            modificarStockInventario(idMaterial, -cantNueva);
        } else if ("Activo".equalsIgnoreCase(estadoAnterior) && "Activo".equalsIgnoreCase(estadoNuevo)) {
            int diferencia = cantAnterior - cantNueva;
            if (diferencia != 0) {
                modificarStockInventario(idMaterial, diferencia);
            }
        }
    }

    /* 
     * Método auxiliar interno para actualizar el estado del equipo en base a su condición de devolución.
     */
    private void ajustarInventarioPorCondicion(String idMaterial, String condicion) {
        if (idMaterial == null || condicion == null) return;

        if ("Dañado".equalsIgnoreCase(condicion)) {
            inventarioDAO.actualizarEstado(idMaterial, "Mantenimiento");
        } else if ("Inservible".equalsIgnoreCase(condicion)) {
            inventarioDAO.actualizarEstado(idMaterial, "Baja");
        }
    }

    /* 
     * Método auxiliar interno para ejecutar la consulta SQL de actualización de existencias.
     */
    private void modificarStockInventario(String idMat, int deltaCantidad) {
        String sql = "UPDATE Inventario SET Cantidad = Cantidad + ? WHERE ID_Material = ?";
        try (Connection con = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, deltaCantidad);
            ps.setString(2, idMat);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error al actualizar el inventario: " + e.getMessage());
        }
    }

    @FXML
    public void limpiarFormularioPrestamo() {
        limpiarFormulario();
    }

    /* 
     * Sirve para limpiar los campos del formulario y deseleccionar los elementos de la tabla.
     */
    private void limpiarFormulario() {
        if (txtIdPrestamo != null) txtIdPrestamo.clear();
        if (txtSolicitante != null) txtSolicitante.clear();
        if (txtEquipo != null) txtEquipo.clear();
        if (txtEquipoNombre != null) txtEquipoNombre.clear();
        if (dpFechaSalida != null) dpFechaSalida.setValue(null);
        if (dpFechaDevolucion != null) dpFechaDevolucion.setValue(null);
        if (cbEstadoPrestamo != null) cbEstadoPrestamo.setValue("Activo");
        if (cbCondicion != null) {
            cbCondicion.setValue(null);
            cbCondicion.setDisable(true);
        }
        if (spnCantidad != null && spnCantidad.getValueFactory() != null) {
            spnCantidad.getValueFactory().setValue(1);
        }

        if (txtIdPrestamo != null) txtIdPrestamo.setEditable(true);
        if (txtEquipo != null) txtEquipo.setEditable(true);

        itemSeleccionado = null;
        if (tblPrestamos != null) tblPrestamos.getSelectionModel().clearSelection();
    }

    /* 
     * Método auxiliar interno para desplegar alertas gráficas informativas o de advertencia.
     */
    private void mostrarAlerta(String titulo, String msg, AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    /* Métodos de redirección y control de navegación con soporte para eventos FXML */
    @FXML public void irAInicio(Event e) { irAInicio(); }
    @FXML public void irAInventario(Event e) { irAInventario(); }
    @FXML public void irAPrestamos(Event e) { irAPrestamos(); }
    @FXML public void irAReportes(Event e) { irAReportes(); }
    @FXML public void irAUsuarios(Event e) { irAUsuarios(); }
    @FXML public void irAGestionAmbiental(Event e) { irAGestionAmbiental(); }
    @FXML public void cerrarSesion(Event e) { cerrarSesion(); }

    @FXML public void irAInicio() { cambiarPantalla("Inicio"); }
    @FXML public void irADashboard() { cambiarPantalla("Inicio"); }
    @FXML public void irAInventario() { cambiarPantalla("Inventario"); }
    @FXML public void irAPrestamos() { cambiarPantalla("Prestamos"); } 
    
    /* 
     * Sirve para verificar privilegios administrativos antes de permitir 
     * la navegación hacia el módulo de reportes.
     */
    @FXML 
    public void irAReportes() { 
        String rol = SesionUsuario.rolActual != null ? SesionUsuario.rolActual.trim() : "";
        if ("Administrador".equalsIgnoreCase(rol)) {
            cambiarPantalla("Reportes");
        } else {
            mostrarAlerta("Acceso Denegado", "Esta sección es exclusiva para Administradores.", AlertType.ERROR);
        }
    }

    /* 
     * Sirve para cerrar la sesión activa y redirigir al usuario hacia la pantalla de inicio de sesión.
     */
    @FXML
    public void cerrarSesion() {
        SesionUsuario.rolActual = null;
        cambiarPantalla("InicioSesion");
    }

    /* 
     * Sirve para comprobar el rol del usuario y controlar el acceso 
     * hacia el módulo de administración de usuarios.
     */
    @FXML 
    public void irAUsuarios() { 
        String rol = SesionUsuario.rolActual != null ? SesionUsuario.rolActual.trim() : "";
        if ("Administrador".equalsIgnoreCase(rol)) {
            cambiarPantalla("Usuario");
        } else {
            mostrarAlerta("Acceso Denegado", "No tienes permisos para acceder a esta sección. (Rol actual: " + rol + ")", AlertType.ERROR);
        }
    }

    /* 
     * Sirve para validar los permisos de administrador antes de permitir 
     * la transición hacia el módulo de Gestión Ambiental.
     */
    @FXML
    public void irAGestionAmbiental() {
        String rol = SesionUsuario.rolActual != null ? SesionUsuario.rolActual.trim() : "";
        if ("Administrador".equalsIgnoreCase(rol)) {
            cambiarPantalla("GestionAmbiental");
        } else {
            mostrarAlerta("Acceso Denegado", "Solo el administrador puede acceder a Gestión Ambiental.", AlertType.ERROR);
        }
    }

    /* 
     * Método auxiliar interno para gestionar y ejecutar la transición 
     * entre las distintas vistas FXML de la aplicación.
     */
    private void cambiarPantalla(String fxml) {
        try {
            App.setRoot(fxml);
        } catch (IOException e) {
            System.err.println("Error de navegación: No se pudo abrir " + fxml + ".fxml");
            e.printStackTrace();
        }
    }
}