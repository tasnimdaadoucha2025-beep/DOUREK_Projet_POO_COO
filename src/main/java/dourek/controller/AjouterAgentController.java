
package dourek.controller;

import dourek.Service.ServiceAgent;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.io.IOException;

public class AjouterAgentController {

    @FXML
    private TextField nomField;

    @FXML
    private TextField prenomField;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label messageLabel;

    private ServiceAgent serviceAgent = new ServiceAgent();

    @FXML
    public void handleEnregistrer() {

        String nom = nomField.getText().trim();
        String prenom = prenomField.getText().trim();
        String email = emailField.getText().trim();
        String motDePasse = passwordField.getText();

        if (nom.isEmpty() || prenom.isEmpty()
                || email.isEmpty() || motDePasse.isEmpty()) {

            messageLabel.setText("Veuillez remplir tous les champs.");
            messageLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            messageLabel.setText(
                    "Veuillez saisir une adresse email valide.");
            messageLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        try {
            serviceAgent.creerAgent(
                    nom, prenom, email, motDePasse
            );

            retournerListeAgents();

        } catch (SQLException e) {

            messageLabel.setText("Erreur : " + e.getMessage());
            messageLabel.setStyle("-fx-text-fill: red;");

            e.printStackTrace();
        }
    }

    @FXML
    public void handleAnnuler() {
        retournerListeAgents();
    }

    private void retournerListeAgents() {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/dourek/view/ListeAgentsView.fxml"
                    )
            );

            Scene scene = new Scene(loader.load());

            Stage stage = (Stage) nomField.getScene().getWindow();

            stage.setScene(scene);
            stage.setTitle("Gestion des agents");
            stage.setMaximized(true);
        } catch (IOException e) {

            messageLabel.setText(
                    "Erreur lors du retour à la liste des agents."
            );

            e.printStackTrace();
        }
    }
}
