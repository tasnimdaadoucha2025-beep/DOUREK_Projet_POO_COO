
package dourek.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.stage.Stage;

import java.io.IOException;

public class NavigationAdmin {

    public static void ouvrir(ActionEvent event, String fichierFXML) {
        try {
            Parent root = FXMLLoader.load(
                    NavigationAdmin.class.getResource(
                            "/dourek/view/" + fichierFXML
                    )
            );

            Stage stage = (Stage) ((Node) event.getSource())
                    .getScene()
                    .getWindow();

            stage.getScene().setRoot(root);

        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
        }
    }
}
