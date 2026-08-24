package utng.gtid232.adla;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Clase principal App encargada de arrancar la interfaz gráfica en JavaFX,
 * gestionar la navegación entre vistas FXML y controlar el ciclo de vida de la ventana.
 * 
 * <<fue hecha por Daniel Delgado Torres>>
 */
public class App extends Application {

    private static Scene scene;

    /*
     * Inicializa el Stage principal con la vista de inicio de sesión y 
     * dimensiones predefinidas.
     */
    @Override
    public void start(Stage stage) throws IOException {
        scene = new Scene(loadFXML("InicioSesion"), 1228, 749);
        stage.setTitle("Sistema ADLA - Inicio de Sesión");
        stage.setScene(scene);
        stage.setResizable(true); 
        stage.show();
    }

    /*
     * Permite cambiar la vista activa de la escena cargando un nuevo archivo FXML.
     */
    public static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    /*
     * Método auxiliar para localizar y cargar los 
     * archivos FXML dentro de los recursos del proyecto, con depuración incluida.
     */
    private static Parent loadFXML(String fxml) throws IOException {
        String ruta = "/utng/gtid232/adla/" + fxml + ".fxml";
        
        // Diagnóstico rápido para verificar la ruta en consola
        java.net.URL resourceUrl = App.class.getResource(ruta);
        if (resourceUrl == null) {
            System.err.println("¡ERROR CRÍTICO! No se encontró el archivo FXML en la ruta: " + ruta);
            throw new IOException("No se pudo encontrar el archivo FXML: " + ruta);
        }
        
        FXMLLoader fxmlLoader = new FXMLLoader(resourceUrl);
        return fxmlLoader.load();
    }

    /*
     * Punto de entrada de la aplicación Java.
     */
    public static void main(String[] args) {
        launch();
    }
}