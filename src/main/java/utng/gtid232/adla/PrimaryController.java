package utng.gtid232.adla;

import javafx.fxml.FXML;
import java.io.IOException;

public class PrimaryController {

    @FXML
    private void irAInventario() throws IOException {
        App.setRoot("Inventario");
    }

    @FXML
    private void irAPrestamos() throws IOException {
        App.setRoot("Prestamos"); 
    }
}