package utng.gtid232.adla.controlador;

/* 
 * <<Fue hecha por "Ángel Daniel Landeros Arredondo">>
 * Esta clase sirve para gestionar de forma centralizada la pantalla principal 
 * de la aplicación, controlando métricas generales de inventario y la navegación 
 * segura basada en los roles de usuario.
 */

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.input.MouseEvent;
import utng.gtid232.adla.dao.InicioDAO;
import utng.gtid232.adla.dao.PrestamoDAO;
import utng.gtid232.adla.modelo.Inicio;
import utng.gtid232.adla.App;
import utng.gtid232.adla.modelo.SesionUsuario; 
import java.io.IOException;

public class InicioController {

    /* Elementos gráficos de la interfaz de inicio inyectados desde FXML */
    @FXML private Label lblTotalEquipos;
    @FXML private Label lblPrestamosActivos;
    @FXML private Label lblStockMinimo;
    @FXML private Pane paneStockMinimo;
    @FXML private HBox menuUsuarios; 

    /* Objetos de acceso a datos para consultar las métricas del sistema */
    private final InicioDAO inicioDAO = new InicioDAO();
    private final PrestamoDAO prestamoDAO = new PrestamoDAO(); 

    /* Constantes de estilo visual para la tarjeta de stock mínimo */
    private static final String ESTILO_STOCK_NORMAL =
        "-fx-background-color: #1E1E4F; -fx-background-radius: 15; -fx-border-color: #3C3D5B; -fx-border-radius: 15; -fx-border-width: 1;";
    private static final String ESTILO_STOCK_ALERTA =
        "-fx-background-color: #4A1E1E; -fx-background-radius: 15; -fx-border-color: #FF5C5C; -fx-border-radius: 15; -fx-border-width: 2;";

    /* 
     * Método inicial que se ejecuta automáticamente al cargar la vista para 
     * poblar los contadores y métricas generales del sistema.
     */
    @FXML
    public void initialize() {
        Inicio datosInicio = inicioDAO.obtenerDatos();
        if (datosInicio != null) {
            if (lblTotalEquipos != null) {
                lblTotalEquipos.setText(String.valueOf(datosInicio.getTotalEquipos()));
            }
            if (lblStockMinimo != null) {
                int stockBajo = datosInicio.getStockMinimo();
                lblStockMinimo.setText(String.valueOf(stockBajo));

                if (paneStockMinimo != null) {
                    paneStockMinimo.setStyle(stockBajo > 0 ? ESTILO_STOCK_ALERTA : ESTILO_STOCK_NORMAL);
                }
            }
        }

        if (lblPrestamosActivos != null) {
            int activos = prestamoDAO.contarPrestamosActivos();
            lblPrestamosActivos.setText(String.valueOf(activos));
        }

        if (menuUsuarios != null) {
            menuUsuarios.setVisible(true);
            menuUsuarios.setManaged(true);
        }
    }

    /* 
     * Sirve para activar el filtro de stock bajo y redirigir al usuario 
     * directamente al módulo de inventario.
     */
    @FXML
    private void verStockMinimo() {
        try {
            utng.gtid232.adla.controlador.InventarioController.filtrarStockBajo = true;
            App.setRoot("Inventario");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /* 
     * Sirve para redirigir al usuario hacia la pantalla principal de inicio.
     */
    @FXML
    public void irAInicio(MouseEvent evento) { 
        cambiarPantalla("Inicio"); 
    }

    /* 
     * Sirve para redirigir al usuario hacia el módulo de gestión de inventario.
     */
    @FXML
    public void irAInventario(MouseEvent evento) { 
        cambiarPantalla("Inventario"); 
    }

    /* 
     * Sirve para redirigir al usuario hacia el módulo de control de préstamos.
     */
    @FXML
    public void irAPrestamos(MouseEvent evento) { 
        cambiarPantalla("Prestamos"); 
    }

    /* 
     * Sirve para validar que el usuario actual tenga permisos de administrador 
     * antes de permitir el acceso al módulo de gestión ambiental.
     */
    @FXML
    public void irAGestionAmbiental(MouseEvent evento) {
        String rol = SesionUsuario.rolActual != null ? SesionUsuario.rolActual.trim() : "";
        
        if ("Administrador".equalsIgnoreCase(rol)) {
            cambiarPantalla("GestionAmbiental");
        } else {
            Alert alerta = new Alert(AlertType.ERROR);
            alerta.setTitle("Acceso Denegado");
            alerta.setHeaderText(null);
            alerta.setContentText("Solo el administrador puede acceder a Gestión Ambiental. (Rol actual: " + rol + ")");
            alerta.showAndWait();
        }
    }

    /* 
     * Sirve para comprobar el rol del usuario y permitir la navegación 
     * hacia el módulo de reportes si cuenta con privilegios administrativos.
     */
    @FXML
    public void irAReportes(MouseEvent evento) { 
        String rol = SesionUsuario.rolActual != null ? SesionUsuario.rolActual.trim() : "";
        
        if ("Administrador".equalsIgnoreCase(rol)) {
            cambiarPantalla("Reportes");
        } else {
            Alert alerta = new Alert(AlertType.ERROR);
            alerta.setTitle("Acceso Denegado");
            alerta.setHeaderText(null);
            alerta.setContentText("No tienes permisos para acceder a los reportes. (Rol actual: " + rol + ")");
            alerta.showAndWait();
        }
    }

    /* 
     * Sirve para verificar los permisos del rol activo y controlar el acceso 
     * hacia el módulo de administración de usuarios.
     */
    @FXML 
    public void irAUsuarios(MouseEvent evento) { 
        String rol = SesionUsuario.rolActual != null ? SesionUsuario.rolActual.trim() : "";
        
        if ("Administrador".equalsIgnoreCase(rol)) {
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
     * Método auxiliar interno para gestionar y ejecutar la transición 
     * entre las distintas vistas FXML de la aplicación.
     */
    private void cambiarPantalla(String fxml) {
        try {
            App.setRoot(fxml);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /* 
     * Sirve para cerrar la sesión activa del usuario actual, limpiar las credenciales 
     * temporales y retornar a la pantalla de inicio de sesión.
     */
    @FXML
    public void cerrarSesion() {
        try {
            SesionUsuario.rolActual = null; 
            App.setRoot("InicioSesion");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}