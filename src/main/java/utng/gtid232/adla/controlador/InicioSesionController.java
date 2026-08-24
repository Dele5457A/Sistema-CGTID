package utng.gtid232.adla.controlador;

/* 
 * <<Fue hecha por Ángel Daniel Landeros Arredondo>>
 * Esta clase sirve para gestionar la vista de inicio de sesión del sistema,
 * validando las credenciales de los usuarios, controlando el estado de la sesión activa
 * y administrando la visibilidad de la contraseña y la navegación hacia el registro.
 */

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import utng.gtid232.adla.App;
import utng.gtid232.adla.dao.UsuarioDAO;
import utng.gtid232.adla.modelo.Usuario;
import utng.gtid232.adla.modelo.SesionUsuario;

import java.io.IOException;

public class InicioSesionController {

    /* Elementos de entrada de texto e indicadores de mensaje en la interfaz de login */
    @FXML private TextField txtUsuario; 
    @FXML private PasswordField txtPassword;
    @FXML private TextField txtVisiblePassword; 
    @FXML private Label lblMensaje;
    @FXML private Label lblMensajeOlvido;

    /* Objeto para validar credenciales y estados de usuario contra la base de datos */
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    
    /* Bandera interna para controlar si la contraseña se muestra en texto plano o oculta */
    private boolean passwordVisible = false;

    /* 
     * Método inicial que se ejecuta al cargar la vista para configurar 
     * el enlace dinámico entre el campo oculto y el campo de texto visible de contraseña.
     */
    @FXML
    public void initialize() {
        if (txtVisiblePassword != null) {
            txtVisiblePassword.managedProperty().bind(txtVisiblePassword.visibleProperty());
            txtPassword.managedProperty().bind(txtPassword.visibleProperty());
            
            txtVisiblePassword.setVisible(false);
            txtVisiblePassword.textProperty().bindBidirectional(txtPassword.textProperty());
        }
    }

    /* 
     * Sirve para verificar que los campos no estén vacíos, validar las credenciales 
     * del usuario y gestionar la transición hacia la pantalla principal o mostrar errores.
     */
    @FXML
    private void iniciarSesion() {
        String usuarioOrCorreo = txtUsuario.getText() != null ? txtUsuario.getText().trim() : "";
        String password = txtPassword.getText();

        if (usuarioOrCorreo.isEmpty() || password.isEmpty()) {
            mostrarMensaje("Por favor, completa todos los campos.", "#ff6b6b");
            return;
        }

        Usuario usuarioLogueado = usuarioDAO.validarLogin(usuarioOrCorreo, password);

        if (usuarioLogueado != null) {
            SesionUsuario.rolActual = usuarioLogueado.getRol();
            SesionUsuario.setUsuarioActual(usuarioLogueado.getUsuario()); 

            mostrarMensaje("¡Bienvenido!", "#51cf66");
            
            javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(javafx.util.Duration.seconds(0.3));
            pause.setOnFinished(event -> {
                try {
                    App.setRoot("Inicio"); 
                } catch (IOException e) {
                    System.err.println("--- ERROR AL CAMBIAR DE PANTALLA ---");
                    e.printStackTrace();
                    mostrarMensaje("No se pudo cargar la siguiente pantalla.", "#ff6b6b");
                }
            });
            pause.play();

        } else {
            String estado = usuarioDAO.verificarEstadoUsuario(usuarioOrCorreo);

            if ("Inactivo".equalsIgnoreCase(estado)) {
                mostrarMensaje("Su cuenta se encuentra inactiva.", "#ff6b6b");
            } else {
                mostrarMensaje("Usuario o contraseña incorrectos.", "#ff6b6b");
            }
        }
    }

    /* 
     * Sirve para redirigir al usuario hacia la pantalla de registro 
     * en caso de que necesite dar de alta una cuenta nueva.
     */
    @FXML
    private void irARegistro() {
        try {
            App.setRoot("Registro"); 
        } catch (IOException e) {
            mostrarMensaje("Error al abrir la pantalla de registro.", "#ff6b6b");
            e.printStackTrace();
        }
    }

    /* 
     * Método auxiliar interno para actualizar el contenido visual 
     * y el color del texto de notificación en la interfaz.
     */
    private void mostrarMensaje(String mensaje, String colorHex) {
        if (lblMensaje != null) {
            lblMensaje.setStyle("-fx-text-fill: " + colorHex + ";");
            lblMensaje.setText(mensaje);
        }
    }

    /* 
     * Sirve para alternar dinámicamente la visibilidad de los caracteres 
     * en el campo de contraseña de la interfaz de usuario.
     */
    @FXML
    private void toggleMostrarPassword() {
        passwordVisible = !passwordVisible;
        
        if (txtPassword != null && txtVisiblePassword != null) {
            txtPassword.setVisible(!passwordVisible);
            txtVisiblePassword.setVisible(passwordVisible);
        }
    }

    /* 
     * Sirve para activar y desplegar el aviso informativo 
     * destinado a la recuperación de contraseña olvidada.
     */
    @FXML
    private void olvidePassword() {
        if (lblMensajeOlvido != null) {
            lblMensajeOlvido.setVisible(true);
            lblMensajeOlvido.setManaged(true);
        }
    }
}