package utng.gtid232.adla.controlador;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.MouseEvent;

import org.mindrot.jbcrypt.BCrypt;
import utng.gtid232.adla.App;
import utng.gtid232.adla.dao.UsuarioDAO;
import utng.gtid232.adla.modelo.SesionUsuario;
import utng.gtid232.adla.modelo.Usuario;

import java.io.IOException;
import java.util.regex.Pattern;

/**
 * Clase controladora para gestionar el proceso de registro de nuevos usuarios en el sistema.
 * Maneja la validación de formularios, control de visibilidad de contraseñas y operaciones con la base de datos.
 * 
 * <<Fue hecha por Omar Enrique Cano Gómez>>
 */
public class RegistroController {

    @FXML private TextField txtNombre;
    @FXML private TextField txtApellidos;
    @FXML private TextField txtUsuario;
    @FXML private TextField txtCorreo;
    
    @FXML private PasswordField txtPassword;
    @FXML private TextField txtVisiblePassword;
    
    @FXML private PasswordField txtConfirmarPassword;
    @FXML private TextField txtVisibleConfirmar;
    
    @FXML private ComboBox<String> cmbTipoUsuario;
    @FXML private Label lblMensaje;

    /* Instancia del DAO para operaciones de usuario y banderas de control para la visibilidad de contraseñas */
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private boolean passwordVisible = false;
    private boolean confirmarVisible = false;

    // Patrón de expresión regular para validar formato de correo electrónico real
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$");

    /**
     * Método de inicialización automática de JavaFX.
     * Carga las opciones predeterminadas en el ComboBox y establece los enlaces bidireccionales 
     * entre los campos de contraseña enmascarada y los de texto visible.
     */
    @FXML
    public void initialize() {
        if (cmbTipoUsuario != null && cmbTipoUsuario.getItems().isEmpty()) {
            cmbTipoUsuario.getItems().addAll("Usuario", "Administrador");
            cmbTipoUsuario.setValue("Usuario");
        }

        if (txtVisiblePassword != null) {
            txtVisiblePassword.managedProperty().bind(txtVisiblePassword.visibleProperty());
            txtVisiblePassword.setVisible(false);
            txtVisiblePassword.textProperty().bindBidirectional(txtPassword.textProperty());
        }

        if (txtVisibleConfirmar != null) {
            txtVisibleConfirmar.managedProperty().bind(txtVisibleConfirmar.visibleProperty());
            txtVisibleConfirmar.setVisible(false);
            txtVisibleConfirmar.textProperty().bindBidirectional(txtConfirmarPassword.textProperty());
        }
    }

    /**
     * Valida los datos ingresados en el formulario (campos vacíos, duplicados, existencia de administrador, 
     * formato de correo, longitud y coincidencia de contraseñas) y registra al nuevo usuario en el sistema.
     */
    @FXML
    private void registrarUsuario() {
        String nombre = txtNombre.getText() != null ? txtNombre.getText().trim() : "";
        String apellidos = txtApellidos.getText() != null ? txtApellidos.getText().trim() : "";
        String usuarioStr = txtUsuario.getText() != null ? txtUsuario.getText().trim() : "";
        String correo = txtCorreo.getText() != null ? txtCorreo.getText().trim() : "";
        String password = txtPassword.getText();
        String confirmar = txtConfirmarPassword.getText();
        String rol = cmbTipoUsuario.getValue() != null ? cmbTipoUsuario.getValue() : "Usuario";

        if (nombre.isEmpty() || usuarioStr.isEmpty() || password.isEmpty() || confirmar.isEmpty()) {
            mostrarMensaje("Por favor, completa los campos obligatorios.", "#ff6b6b");
            return;
        }

        if (usuarioDAO.existeUsuario(usuarioStr)) {
            mostrarMensaje("El nombre de usuario ya está en uso. Elige otro.", "#ff6b6b");
            return;
        }

        // Validación para evitar palabras aleatorias (como "asadssad") y exigir un correo real
        if (correo.isEmpty() || !EMAIL_PATTERN.matcher(correo).matches()) {
            mostrarMensaje("Ingresa un correo electrónico válido (ej. correo@gmail.com).", "#ff6b6b");
            return;
        }

        if ("Administrador".equalsIgnoreCase(rol) && usuarioDAO.existeAdministrador()) {
            mostrarMensaje("Ya existe un Administrador. Necesita permiso del administrador.", "#ff6b6b");
            return;
        }

        if (password.length() < 8) {
            mostrarMensaje("La contraseña es muy corta o poco segura. Debe tener al menos 8 caracteres.", "#ff6b6b");
            return;
        }

        if (!password.equals(confirmar)) {
            mostrarMensaje("Las contraseñas no coinciden.", "#ff6b6b");
            return;
        }

        String passwordSegura = BCrypt.hashpw(password, BCrypt.gensalt());

        /* Crear y encapsular los datos dentro del objeto modelo Usuario */
        Usuario nuevoUsuario = new Usuario();
        nuevoUsuario.setNombre(nombre);
        nuevoUsuario.setApellidos(apellidos);
        nuevoUsuario.setUsuario(usuarioStr);
        nuevoUsuario.setCorreo(correo);
        nuevoUsuario.setContrasena(passwordSegura);
        nuevoUsuario.setRol(rol);
        nuevoUsuario.setEstado("Activo"); 
        boolean guardado = usuarioDAO.guardar(nuevoUsuario);

        if (guardado) {
            mostrarMensaje("¡Usuario registrado con éxito!", "#51cf66");
            javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(javafx.util.Duration.seconds(1.0));
            pause.setOnFinished(event -> cancelar());
            pause.play();
        } else {
            mostrarMensaje("Error al registrar en la base de datos.", "#ff6b6b");
        }
    }

    /**
     * Alterna dinámicamente la visibilidad de los caracteres en el campo de la contraseña principal.
     */
    @FXML
    private void toggleMostrarPassword() {
        passwordVisible = !passwordVisible;
        if (txtPassword != null && txtVisiblePassword != null) {
            txtPassword.setVisible(!passwordVisible);
            txtPassword.setManaged(!passwordVisible);
            txtVisiblePassword.setVisible(passwordVisible);
            txtVisiblePassword.setManaged(passwordVisible);
        }
    }

    /**
     * Alterna dinámicamente la visibilidad de los caracteres en el campo de confirmación de contraseña.
     */
    @FXML
    private void toggleMostrarConfirmar() {
        confirmarVisible = !confirmarVisible;
        if (txtConfirmarPassword != null && txtVisibleConfirmar != null) {
            txtConfirmarPassword.setVisible(!confirmarVisible);
            txtConfirmarPassword.setManaged(!confirmarVisible);
            txtVisibleConfirmar.setVisible(confirmarVisible);
            txtVisibleConfirmar.setManaged(confirmarVisible);
        }
    }

    /**
     * Borra todo el texto escrito en los campos de texto y limpia las etiquetas de mensajes.
     */
    @FXML
    private void limpiarCampos() {
        if (txtNombre != null) txtNombre.clear();
        if (txtApellidos != null) txtApellidos.clear();
        if (txtUsuario != null) txtUsuario.clear();
        if (txtCorreo != null) txtCorreo.clear();
        if (txtPassword != null) txtPassword.clear();
        if (txtConfirmarPassword != null) txtConfirmarPassword.clear();
        if (lblMensaje != null) lblMensaje.setText("");
    }

    /**
     * Realiza la redirección de vuelta hacia la pantalla principal de inicio de sesión.
     */
    @FXML
    private void cancelar() {
        cambiarPantalla("InicioSesion");
    }

    /**
     * Muestra avisos, alertas o errores informativos en la interfaz con un color dinámico en formato hexadecimal.
     */
    private void mostrarMensaje(String mensaje, String colorHex) {
        if (lblMensaje != null) {
            lblMensaje.setStyle("-fx-text-fill: " + colorHex + ";");
            lblMensaje.setText(mensaje);
        }
    }

    @FXML
    public void irAGestionAmbiental(MouseEvent evento) {
        irAGestionAmbiental();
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
            mostrarAlerta("Acceso Denegado", "Solo el administrador puede acceder a Gestión Ambiental.", AlertType.ERROR);
        }
    }

    private void mostrarAlerta(String titulo, String msg, AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void cambiarPantalla(String fxml) {
        try {
            App.setRoot(fxml);
        } catch (IOException e) {
            mostrarMensaje("Error al cambiar de pantalla: " + fxml, "#ff6b6b");
            e.printStackTrace();
        }
    }
}