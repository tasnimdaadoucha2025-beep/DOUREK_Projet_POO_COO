package dourek.controller;

import dourek.Service.ServiceAuthentification;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class ConnexionController {

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField motDePasseField;

    @FXML
    private Label messageLabel;

    private ServiceAuthentification serviceAuthentification =
            new ServiceAuthentification();

    @FXML
    public void handleConnexion() {

        // Récupération des informations saisies
        String email = emailField.getText();
        String motDePasse = motDePasseField.getText();

        // Vérification des champs
        if (email.isEmpty() || motDePasse.isEmpty()) {
            messageLabel.setText("Veuillez remplir tous les champs.");
            return;
        }

        // Vérification de l'authentification
        String role = serviceAuthentification.authentifier(
                email, motDePasse
        );

        // Si l'authentification échoue
        if (role == null) {
            messageLabel.setText(
                    "Email ou mot de passe incorrect."
            );
            return;
        }

        // Redirection de l'administrateur vers le Dashboard
        if (role.equals("ADMINISTRATEUR")) {

            try {

                // Chargement du Dashboard administrateur
                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource(
                                "/dourek/view/DashboardView.fxml"
                        )
                );

                Parent root = loader.load();

                // Récupération de la fenêtre actuelle
                Stage stage = (Stage) emailField.getScene()
                        .getWindow();

                // Création de la nouvelle scène
                Scene scene = new Scene(root);

                // Remplacement de la scène de connexion
                stage.setScene(scene);

                // Modification du titre
                stage.setTitle("DOUREK - Espace Administrateur");

                // Affichage en plein écran
                stage.setMaximized(true);

                // Affichage du Dashboard
                stage.show();

            } catch (IOException e) {

                // Gestion de l'erreur de chargement
                messageLabel.setText(
                        "Erreur lors de l'ouverture du Dashboard."
                );

                e.printStackTrace();
            }
        }
    }
}
