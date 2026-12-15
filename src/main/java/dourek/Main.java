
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
        
        Parent vueGuichets = FXMLLoader.load(
                getClass().getResource("/dourek/view/GuichetView.fxml"));
        Stage fenetreGuichets = new Stage();
        fenetreGuichets.setTitle("DOUREK - Gestion des guichets");
        fenetreGuichets.setScene(new Scene(vueGuichets));
        fenetreGuichets.show();
    }

    public static void main(String[] args) {
        Application.launch(args);


    }
}

