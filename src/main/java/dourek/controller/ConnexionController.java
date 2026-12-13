package dourek.controller;

import dourek.Service.ServiceAuthentification;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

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

        String email = emailField.getText();
        String motDePasse = motDePasseField.getText();

        if (email.isEmpty() || motDePasse.isEmpty()) {
            messageLabel.setText("Veuillez remplir tous les champs.");
            return;
        }

        String role = serviceAuthentification.authentifier(
                email, motDePasse
        );

        if (role == null) {
            messageLabel.setText(
                    "Email ou mot de passe incorrect."
            );
        } else {
            messageLabel.setText(
                    "Connexion réussie ! Votre rôle : " + role
            );
        }
    }
}

