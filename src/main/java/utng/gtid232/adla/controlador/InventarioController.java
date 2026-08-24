package utng.gtid232.adla.controlador;

/* 
 * <<Fue hecha por Ángel Daniel Landeros Arredondo>>
 * Esta clase sirve para gestionar el módulo de inventario del sistema,
 * permitiendo registrar, actualizar, eliminar y filtrar equipos o materiales,
 * así como administrar la navegación general y la validación de roles.
 */

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import utng.gtid232.adla.App;
import utng.gtid232.adla.dao.InventarioDAO;
import utng.gtid232.adla.modelo.Inventario;
import utng.gtid232.adla.modelo.SesionUsuario;
import java.util.stream.Collectors;

public class InventarioController {

    /* Elementos gráficos de entrada, selección y contenedores del formulario */
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private ChoiceBox<String> cbCategoria; 
    @FXML private Spinner<Integer> spCantidad;
    @FXML private ChoiceBox<String> cbEstado;
    @FXML private HBox menuUsuarios;

    /* Botones de control para las operaciones CRUD del inventario */
    @FXML private Button btnAgregar;
    @FXML private Button btnModificar;
    @FXML private Button btnEliminar;
    @FXML private Button btnLimpiar;

    /* Campos de texto y selectores para la filtración de registros en la vista */
    @FXML private TextField txtBuscarId;
    @FXML private TextField txtBuscarNombre;
    @FXML private ChoiceBox<String> cbFiltroCategoria;
    @FXML private ChoiceBox<String> cbFiltroEstado;

    /* Componentes para desplegar y enlazar los datos tabulares del inventario */
    @FXML private TableView<Inventario> tblInventario;
    @FXML private TableColumn<Inventario, String> colCodigo;
    @FXML private TableColumn<Inventario, String> colNombre;
    @FXML private TableColumn<Inventario, String> colCategoria;
    @FXML private TableColumn<Inventario, Integer> colCantidad;
    @FXML private TableColumn<Inventario, String> colEstado;

    /* Objetos y variables de apoyo lógico para la gestión de datos */
    private final InventarioDAO inventarioDAO = new InventarioDAO();
    private final ObservableList<Inventario> listaTabla = FXCollections.observableArrayList();
    private FilteredList<Inventario> listaFiltrada;
    private Inventario itemSeleccionado;

    public static boolean filtrarStockBajo = false;

    /* 
     * Método inicial que se ejecuta al cargar la vista para configurar celdas, 
     * pobladores, oyentes de selección, filtros y permisos basados en el rol activo.
     */
    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("idInventario"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));
        colCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        spCantidad.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 500, 1));

        cbCategoria.getItems().clear();
        cbCategoria.getItems().addAll("Consumibles", "No Consumibles");
        cbCategoria.setValue("Consumibles");

        cbEstado.getItems().clear();
        cbEstado.getItems().addAll("Disponible", "Mantenimiento", "Baja");
        cbEstado.setValue("Disponible");

        tblInventario.getSelectionModel().selectedItemProperty().addListener(
            (obs, viejo, nuevo) -> {
                itemSeleccionado = nuevo;
                if (nuevo != null && esAdmin()) {
                    cargarCamposDesdeSeleccion();
                }
            }
        );

        tblInventario.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        if (cbFiltroCategoria != null) {
            cbFiltroCategoria.getItems().clear();
            cbFiltroCategoria.getItems().addAll("Todas", "Consumibles", "No Consumibles");
            cbFiltroCategoria.setValue("Todas");
        }
        if (cbFiltroEstado != null) {
            cbFiltroEstado.getItems().clear();
            cbFiltroEstado.getItems().addAll("Todos", "Disponible", "Mantenimiento", "Baja");
            cbFiltroEstado.setValue("Todos");
        }

        listaFiltrada = new FilteredList<>(listaTabla, item -> true);
        tblInventario.setItems(listaFiltrada);

        if (txtBuscarId != null) {
            txtBuscarId.textProperty().addListener((obs, viejo, nuevo) -> aplicarFiltros());
        }
        if (txtBuscarNombre != null) {
            txtBuscarNombre.textProperty().addListener((obs, viejo, nuevo) -> aplicarFiltros());
        }
        if (cbFiltroCategoria != null) {
            cbFiltroCategoria.valueProperty().addListener((obs, viejo, nuevo) -> aplicarFiltros());
        }
        if (cbFiltroEstado != null) {
            cbFiltroEstado.valueProperty().addListener((obs, viejo, nuevo) -> aplicarFiltros());
        }

        aplicarPermisosPorRol();
        cargarDatos();
    }

    /* 
     * Sirve para comprobar de manera interna si el usuario actual posee 
     * privilegios de Administrador en su sesión activa.
     */
    private boolean esAdmin() {
        String rol = SesionUsuario.rolActual != null ? SesionUsuario.rolActual.trim() : "";
        return "Administrador".equalsIgnoreCase(rol);
    }

    /* 
     * Sirve para restringir la interacción con los campos de entrada y botones CRUD 
     * deshabilitándolos si el usuario no cuenta con un rol administrativo.
     */
    private void aplicarPermisosPorRol() {
        boolean admin = esAdmin();

        if (txtCodigo != null) txtCodigo.setDisable(!admin);
        if (txtNombre != null) txtNombre.setDisable(!admin);
        if (cbCategoria != null) cbCategoria.setDisable(!admin);
        if (spCantidad != null) spCantidad.setDisable(!admin);
        if (cbEstado != null) cbEstado.setDisable(!admin);

        if (btnAgregar != null) btnAgregar.setDisable(!admin);
        if (btnModificar != null) btnModificar.setDisable(!admin);
        if (btnEliminar != null) btnEliminar.setDisable(!admin);
        if (btnLimpiar != null) btnLimpiar.setDisable(!admin);
    }

    /* 
     * Sirve para aplicar criterios dinámicos de filtrado en tiempo real 
     * sobre los elementos de la tabla basándose en ID, nombre, categoría y estado.
     */
    private void aplicarFiltros() {
        if (listaFiltrada == null) return;

        String textoId = (txtBuscarId != null && txtBuscarId.getText() != null)
                ? txtBuscarId.getText().trim().toLowerCase() : "";
        String textoNombre = (txtBuscarNombre != null && txtBuscarNombre.getText() != null)
                ? txtBuscarNombre.getText().trim().toLowerCase() : "";
        String categoriaSeleccionada = (cbFiltroCategoria != null) ? cbFiltroCategoria.getValue() : "Todas";
        String estadoSeleccionado = (cbFiltroEstado != null) ? cbFiltroEstado.getValue() : "Todos";

        listaFiltrada.setPredicate(item -> {
            if (item == null) return false;

            boolean coincideId = textoId.isEmpty()
                    || (item.getIdInventario() != null && item.getIdInventario().toLowerCase().contains(textoId));

            boolean coincideNombre = textoNombre.isEmpty()
                    || (item.getNombre() != null && item.getNombre().toLowerCase().contains(textoNombre));

            boolean coincideCategoria = categoriaSeleccionada == null || "Todas".equals(categoriaSeleccionada)
                    || categoriaSeleccionada.equalsIgnoreCase(item.getCategoria());

            boolean coincideEstado = estadoSeleccionado == null || "Todos".equals(estadoSeleccionado)
                    || estadoSeleccionado.equalsIgnoreCase(item.getEstado());

            return coincideId && coincideNombre && coincideCategoria && coincideEstado;
        });
    }

    /* 
     * Sirve para restablecer los campos de búsqueda y filtros a sus valores predeterminados 
     * mostrando nuevamente todos los registros.
     */
    @FXML
    private void limpiarFiltros() {
        if (txtBuscarId != null) txtBuscarId.clear();
        if (txtBuscarNombre != null) txtBuscarNombre.clear();
        if (cbFiltroCategoria != null) cbFiltroCategoria.setValue("Todas");
        if (cbFiltroEstado != null) cbFiltroEstado.setValue("Todos");
    }

    /* 
     * Método auxiliar interno para consultar la base de datos y cargar los registros 
     * en la lista principal de la tabla, considerando filtros especiales como stock bajo.
     */
    private void cargarDatos() {
        listaTabla.clear();
        
        if (filtrarStockBajo) {
            listaTabla.addAll(
                inventarioDAO.obtenerTodos().stream()
                    .filter(p -> p.getCantidad() <= 10)
                    .collect(Collectors.toList())
            );
            filtrarStockBajo = false; 
        } else {
            listaTabla.addAll(inventarioDAO.obtenerTodos());
        }
    }

    /* 
     * Método auxiliar interno para transferir la información del elemento seleccionado 
     * en la tabla hacia los campos del formulario para su visualización o edición.
     */
    private void cargarCamposDesdeSeleccion() {
        txtCodigo.setText(itemSeleccionado.getIdInventario());
        txtNombre.setText(itemSeleccionado.getNombre());
        cbCategoria.setValue(itemSeleccionado.getCategoria());
        spCantidad.getValueFactory().setValue(itemSeleccionado.getCantidad());
        cbEstado.setValue(itemSeleccionado.getEstado());

        txtCodigo.setEditable(false);
        txtCodigo.setStyle("-fx-opacity: 0.7;");
    }

    /* 
     * Sirve para validar los campos obligatorios, crear una nueva entidad de inventario 
     * y registrarla de manera persistente en la base de datos.
     */
    @FXML
    private void registrarEquipo() {
        if (!esAdmin()) {
            mostrarAlerta("Acceso Denegado", "Solo los administradores pueden registrar equipos.", Alert.AlertType.ERROR);
            return;
        }

        if (validarCampos()) {
            Inventario item = new Inventario();
            item.setIdInventario(txtCodigo.getText().trim());
            item.setNombre(txtNombre.getText().trim());
            item.setCategoria(cbCategoria.getValue());
            item.setCantidad(spCantidad.getValue());
            item.setEstado(cbEstado.getValue());

            if (inventarioDAO.insertar(item)) {
                mostrarAlerta("Éxito", "Registro agregado correctamente.", Alert.AlertType.INFORMATION);
                limpiarFormulario();
                cargarDatos();
            } else {
                mostrarAlerta("Error", "No se pudo guardar el registro en la base de datos.", Alert.AlertType.ERROR);
            }
        }
    }

    /* 
     * Sirve para actualizar los datos de un equipo previamente seleccionado 
     * enviando los cambios modificados al objeto DAO correspondiente.
     */
    @FXML
    private void editarEquipo() {
        if (!esAdmin()) {
            mostrarAlerta("Acceso Denegado", "Solo los administradores pueden modificar equipos.", Alert.AlertType.ERROR);
            return;
        }

        if (itemSeleccionado == null) {
            mostrarAlerta("Aviso", "Selecciona un registro de la tabla.", Alert.AlertType.WARNING);
            return;
        }

        if (validarCampos()) {
            itemSeleccionado.setIdInventario(txtCodigo.getText().trim());
            itemSeleccionado.setNombre(txtNombre.getText().trim());
            itemSeleccionado.setCategoria(cbCategoria.getValue());
            itemSeleccionado.setCantidad(spCantidad.getValue());
            itemSeleccionado.setEstado(cbEstado.getValue());

            if (inventarioDAO.actualizar(itemSeleccionado)) {
                mostrarAlerta("Éxito", "Registro actualizado correctamente.", Alert.AlertType.INFORMATION);
                limpiarFormulario();
                cargarDatos();
            } else {
                mostrarAlerta("Error", "No se pudo actualizar el registro.", Alert.AlertType.ERROR);
            }
        }
    }

    /* 
     * Sirve para eliminar permanentemente de la base de datos el registro 
     * que se encuentre seleccionado actualmente en la tabla del inventario.
     */
    @FXML
    private void eliminarEquipo() {
        if (!esAdmin()) {
            mostrarAlerta("Acceso Denegado", "Solo los administradores pueden eliminar equipos.", Alert.AlertType.ERROR);
            return;
        }

        if (itemSeleccionado == null) {
            mostrarAlerta("Aviso", "Selecciona un registro de la tabla.", Alert.AlertType.WARNING);
            return;
        }

        if (inventarioDAO.eliminar(itemSeleccionado.getIdInventario())) {
            mostrarAlerta("Éxito", "Registro eliminado correctamente.", Alert.AlertType.INFORMATION);
            limpiarFormulario();
            cargarDatos();
        } else {
            mostrarAlerta("Error", "No se pudo eliminar el registro.", Alert.AlertType.ERROR);
        }
    }

    /* Métodos de redirección y control de navegación hacia diferentes pantallas del sistema */
    @FXML public void irAInicio() { cambiarPantalla("Inicio"); }
    @FXML public void irADashboard() { cambiarPantalla("Inicio"); }
    @FXML public void irAInventario() { cambiarPantalla("Inventario"); }
    @FXML public void irAPrestamos() { cambiarPantalla("Prestamos"); }

    /* 
     * Sirve para validar los permisos de administrador antes de permitir 
     * la transición hacia el módulo de Gestión Ambiental.
     */
    @FXML
    public void irAGestionAmbiental(MouseEvent evento) {
        if (esAdmin()) {
            cambiarPantalla("GestionAmbiental");
        } else {
            mostrarAlerta("Acceso Denegado", "Solo el administrador puede acceder a Gestión Ambiental.", Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void irAGestionAmbiental() {
        irAGestionAmbiental(null);
    }

    /* 
     * Sirve para verificar privilegios administrativos y permitir la navegación 
     * hacia el módulo de reportes del sistema.
     */
    @FXML 
    public void irAReportes() { 
        if (esAdmin()) {
            cambiarPantalla("Reportes");
        } else {
            Alert alerta = new Alert(AlertType.ERROR);
            alerta.setTitle("Acceso Denegado");
            alerta.setHeaderText(null);
            alerta.setContentText("Esta sección es exclusiva para Administradores.");
            alerta.showAndWait();
        }
    }

    /* 
     * Sirve para comprobar el rol del usuario y controlar el acceso 
     * hacia el módulo de administración de usuarios.
     */
    @FXML 
    public void irAUsuarios(MouseEvent evento) { 
        String rol = SesionUsuario.rolActual != null ? SesionUsuario.rolActual.trim() : "";
        if (esAdmin()) {
            cambiarPantalla("Usuario");
        } else {
            Alert alerta = new Alert(AlertType.ERROR);
            alerta.setTitle("Acceso Denegado");
            alerta.setHeaderText(null);
            alerta.setContentText("No tienes permisos para acceder a esta sección. (Rol actual: " + rol + ")");
            alerta.showAndWait();
        }
    }

    /* 
     * Sirve para cerrar la sesión activa actual, limpiar el rol guardado 
     * y redirigir al usuario hacia la pantalla de inicio de sesión.
     */
    @FXML
    public void cerrarSesion() {
        try {
            SesionUsuario.rolActual = null;
            App.setRoot("InicioSesion");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /* 
     * Método auxiliar interno para gestionar y ejecutar la transición 
     * entre las distintas vistas FXML de la aplicación.
     */
    private void cambiarPantalla(String fxml) {
        try {
            App.setRoot(fxml);
        } catch (Exception e) {
            mostrarAlerta("Error de Navegación", "No se encontró el FXML: " + fxml + ".fxml", Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }

    /* 
     * Método auxiliar interno para validar que los campos obligatorios del formulario 
     * no se encuentren vacíos antes de realizar una operación de guardado o edición.
     */
    private boolean validarCampos() {
        if (txtCodigo.getText().trim().isEmpty() ||
            txtNombre.getText().trim().isEmpty()) {
            mostrarAlerta("Campos vacíos", "Llena los campos obligatorios.", Alert.AlertType.WARNING);
            return false;
        }
        return true;
    }

    /* 
     * Sirve para limpiar todos los campos del formulario, restablecer valores por defecto 
     * y quitar la selección actual de la tabla.
     */
    @FXML
    private void limpiarFormulario() {
        if (!esAdmin()) return;

        txtCodigo.clear();
        txtNombre.clear();
        cbCategoria.setValue("Consumibles");
        spCantidad.getValueFactory().setValue(1);
        cbEstado.setValue("Disponible");
        itemSeleccionado = null;
        tblInventario.getSelectionModel().clearSelection();

        txtCodigo.setEditable(true);
        txtCodigo.setStyle("-fx-opacity: 1.0;");
    }

    /* 
     * Método auxiliar interno para desplegar cuadros de diálogo informativos, 
     * de advertencia o de error hacia el usuario.
     */
    private void mostrarAlerta(String titulo, String msg, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}