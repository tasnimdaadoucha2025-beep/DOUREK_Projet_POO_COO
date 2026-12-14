
package dourek;

import dourek.database.DatabaseConnection;
import dourek.database.DatabaseInitializer;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        DatabaseInitializer.initialize();
        // Charger le fichier FXML
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/dourek/view/InscriptionView.fxml")
        );

        Parent root = loader.load();
        // Créer la scène
        Scene scene = new Scene(root);
        stage.setTitle("DOUREK - Inscription citoyen");
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.setResizable(true);
        stage.show();
    }

    public static void main(String[] args) {
        Application.launch(args);


    }
}

