package utng.gtid232.adla.controlador;

import utng.gtid232.adla.dao.UsuarioDAO;
import utng.gtid232.adla.modelo.SesionUsuario;
import utng.gtid232.adla.modelo.Usuario;
import utng.gtid232.adla.App;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.event.Event;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Clase controladora para la gestión, administración y control de cuentas de usuarios en el sistema.
 * Maneja la tabla de usuarios, asignación de roles, cambios de estado y operaciones de búsqueda.
 * 
 * <<fue hecha por Omar Enrique Cano Gómez>>
 */
public class UsuarioController {

    private final UsuarioDAO usuarioDAO;

    /* Inyección de componentes visuales (barra de búsqueda, tabla y columnas) definidos en el FXML */
    @FXML private TextField txtBuscar;
    @FXML private TableView<Usuario> tblUsuarios;
    @FXML private TableColumn<Usuario, Integer> colId;
    @FXML private TableColumn<Usuario, String> colNombre;
    @FXML private TableColumn<Usuario, String> colUsuario;
    @FXML private TableColumn<Usuario, String> colRol;
    @FXML private TableColumn<Usuario, String> colEstado;

    /* Inicializa la instancia del DAO para la comunicación con la base de datos de usuarios */
    public UsuarioController() {
        this.usuarioDAO = new UsuarioDAO();
    }

    /**
     * Método de inicialización automática de JavaFX.
     * Configura las fábricas de celdas para la tabla y carga la lista inicial de usuarios.
     */
    @FXML
    public void initialize() {
        if (colId != null) colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        if (colNombre != null) colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        if (colUsuario != null) colUsuario.setCellValueFactory(new PropertyValueFactory<>("usuario"));
        if (colRol != null) colRol.setCellValueFactory(new PropertyValueFactory<>("rol"));
        if (colEstado != null) colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        // Evita espacios en blanco a la derecha estirando las columnas proporcionalmente
        if (tblUsuarios != null) {
            tblUsuarios.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        }

        cargarTablaUsuarios(listarUsuarios());
    }

    /* Método auxiliar para volcar una lista de objetos Usuario en el TableView de la interfaz */
    private void cargarTablaUsuarios(List<Usuario> lista) {
        if (tblUsuarios != null) {
            ObservableList<Usuario> observableList = FXCollections.observableArrayList(lista);
            tblUsuarios.setItems(observableList);
        }
    }

    /* Método vinculado al campo de búsqueda para filtrar y actualizar los registros de la tabla en tiempo real */
    @FXML
    private void buscarUsuario() {
        String filtro = txtBuscar != null ? txtBuscar.getText() : "";
        List<Usuario> resultados = buscarUsuarios(filtro);
        cargarTablaUsuarios(resultados);
    }

    /**
     * Valida permisos de administrador y otorga el rol de SuperUsuario (Administrador) 
     * al usuario seleccionado en la tabla.
     */
    @FXML
    private void hacerSuperUsuario() {
        if (!"Administrador".equalsIgnoreCase(SesionUsuario.rolActual)) {
            mostrarAlerta(AlertType.ERROR, "Acceso Denegado", "Necesitas permisos del administrador para hacer SuperUsuario.");
            return; 
        }

        Usuario seleccionado = tblUsuarios != null ? tblUsuarios.getSelectionModel().getSelectedItem() : null;
        
        if (seleccionado == null) {
            mostrarAlerta(AlertType.WARNING, "Selección requerida", "Por favor, selecciona un usuario de la tabla.");
            return;
        }

        boolean actualizado = usuarioDAO.actualizarRol(seleccionado.getId(), "Administrador");

        if (actualizado) {
            cargarTablaUsuarios(listarUsuarios());
            mostrarAlerta(AlertType.INFORMATION, "Éxito", "El usuario ahora es Administrador.");
        } else {
            mostrarAlerta(AlertType.ERROR, "Error", "No se pudo actualizar el rol del usuario.");
        }
    }

    /**
     * Valida permisos y remueve los privilegios de administrador al usuario seleccionado,
     * protegiendo unicamente la cuenta principal del sistema ("admin").
     */
    @FXML
    private void quitarSuperUsuario() {
        if (!"Administrador".equalsIgnoreCase(SesionUsuario.rolActual)) {
            mostrarAlerta(AlertType.ERROR, "Acceso Denegado", "Necesitas permisos del administrador para quitar el rol de SuperUsuario.");
            return; 
        }

        Usuario seleccionado = tblUsuarios != null ? tblUsuarios.getSelectionModel().getSelectedItem() : null;
        
        if (seleccionado == null) {
            mostrarAlerta(AlertType.WARNING, "Selección requerida", "Por favor, selecciona un usuario de la tabla.");
            return;
        }

        if ("admin".equalsIgnoreCase(seleccionado.getUsuario())) {
            mostrarAlerta(AlertType.ERROR, "Acción no permitida", "No puedes quitarle el rol de Administrador al usuario principal del sistema.");
            return;
        }

        boolean actualizado = usuarioDAO.actualizarRol(seleccionado.getId(), "Usuario");

        if (actualizado) {
            cargarTablaUsuarios(listarUsuarios());
            mostrarAlerta(AlertType.INFORMATION, "Éxito", "El usuario ahora tiene rol de Usuario estándar.");
        } else {
            mostrarAlerta(AlertType.ERROR, "Error", "No se pudo actualizar el rol del usuario.");
        }
    }

    /* Alterna el estado operativo (Activo / Inactivo) de la cuenta de usuario seleccionada */
    @FXML
    private void cambiarEstadoUsuario() {
        if (!"Administrador".equalsIgnoreCase(SesionUsuario.rolActual)) {
            mostrarAlerta(AlertType.ERROR, "Acceso Denegado", "Necesitas permisos del administrador para cambiar el estado del usuario.");
            return; 
        }

        Usuario seleccionado = tblUsuarios != null ? tblUsuarios.getSelectionModel().getSelectedItem() : null;
        
        if (seleccionado == null) {
            mostrarAlerta(AlertType.WARNING, "Selección requerida", "Por favor, selecciona un usuario de la tabla.");
            return;
        }

        if ("admin".equalsIgnoreCase(seleccionado.getUsuario())) {
            mostrarAlerta(AlertType.ERROR, "Acción no permitida", "No puedes cambiar el estado del usuario principal del sistema.");
            return;
        }

        String nuevoEstado = "Activo".equalsIgnoreCase(seleccionado.getEstado()) ? "Inactivo" : "Activo";
        
        boolean actualizado = usuarioDAO.actualizarEstado(seleccionado.getId(), nuevoEstado);

        if (actualizado) {
            cargarTablaUsuarios(listarUsuarios());
            mostrarAlerta(AlertType.INFORMATION, "Éxito", "El estado del usuario ha cambiado a: " + nuevoEstado);
        } else {
            mostrarAlerta(AlertType.ERROR, "Error", "No se pudo actualizar el estado del usuario.");
        }
    }

    /* Elimina únicamente cuentas con rol de Usuario (no permite eliminar Administradores) */
    @FXML
    private void eliminarUsuario() {
        if (!"Administrador".equalsIgnoreCase(SesionUsuario.rolActual)) {
            mostrarAlerta(AlertType.ERROR, "Acceso Denegado", "Necesitas permisos del administrador para eliminar usuarios.");
            return;
        }

        Usuario seleccionado = tblUsuarios != null ? tblUsuarios.getSelectionModel().getSelectedItem() : null;
        
        if (seleccionado == null) {
            mostrarAlerta(AlertType.WARNING, "Selección requerida", "Por favor, selecciona un usuario de la tabla.");
            return;
        }

        // Restricción: No se permite eliminar a ningún usuario con rol de Administrador
        if ("Administrador".equalsIgnoreCase(seleccionado.getRol())) {
            mostrarAlerta(AlertType.ERROR, "Acción no permitida", "Solo se pueden eliminar cuentas con rol de Usuario. No puedes eliminar administradores.");
            return;
        }

        boolean eliminado = usuarioDAO.eliminar(seleccionado.getId());
        if (eliminado) {
            cargarTablaUsuarios(listarUsuarios());
            mostrarAlerta(AlertType.INFORMATION, "Éxito", "Usuario eliminado correctamente.");
        } else {
            mostrarAlerta(AlertType.ERROR, "Error al eliminar", "No se pudo eliminar el usuario de la base de datos.");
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
    @FXML public void irAUsuarios() { cambiarPantalla("Usuario"); }

    @FXML 
    public void irAReportes() { 
        String rol = SesionUsuario.rolActual != null ? SesionUsuario.rolActual.trim() : "";
        if ("Administrador".equalsIgnoreCase(rol)) {
            cambiarPantalla("Reportes");
        } else {
            mostrarAlerta(AlertType.ERROR, "Acceso Denegado", "Esta sección es exclusiva para Administradores.");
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
            mostrarAlerta(AlertType.ERROR, "Acceso Denegado", "Solo el administrador puede acceder a Gestión Ambiental.");
        }
    }

    /* Método centralizado para la carga de escenas FXML */
    private void cambiarPantalla(String fxml) {
        try {
            App.setRoot(fxml);
        } catch (IOException e) {
            System.err.println("Error al cargar la vista: " + fxml + ".fxml");
            e.printStackTrace();
        }
    }

    /* Método para almacenar un nuevo usuario a través del DAO */
    public boolean guardar(Usuario usuario) {
        if (usuario == null) return false;
        return usuarioDAO.guardar(usuario);
    }

    /* Obtiene la lista completa de todos los usuarios registrados en el sistema */
    public List<Usuario> listarUsuarios() {
        return usuarioDAO.obtenerTodos();
    }

    /* Realiza una búsqueda filtrada de usuarios por coincidencia en nombre o nombre de usuario */
    public List<Usuario> buscarUsuarios(String filtro) {
        List<Usuario> todos = listarUsuarios();
        if (filtro == null || filtro.trim().isEmpty()) {
            return todos;
        }
        String filtroLower = filtro.trim().toLowerCase();
        return todos.stream()
                .filter(u -> (u.getNombre() != null && u.getNombre().toLowerCase().contains(filtroLower)) ||
                             (u.getUsuario() != null && u.getUsuario().toLowerCase().contains(filtroLower)))
                .collect(Collectors.toList());
    }

    /* Cierra la sesión activa actual y redirige a la pantalla de inicio de sesión */
    @FXML
    public void cerrarSesion() {
        SesionUsuario.rolActual = null;
        SesionUsuario.setUsuarioActual(null);
        cambiarPantalla("InicioSesion");
    }

    /**
     * Muestra una ventana emergente de alerta utilizando JavaFX Alert.
     */
    private void mostrarAlerta(AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}