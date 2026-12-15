
package dourek.controller;

import dourek.Service.ServiceInscription;
import dourek.model.utilisateur.Citoyen;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class InscriptionController {

    @FXML
    private TextField nomField;

    @FXML
    private TextField prenomField;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField motDePasseField;

    @FXML
    private PasswordField confirmationField;

    @FXML
    private TextField ageField;

    @FXML
    private CheckBox handicapCheckBox;

    @FXML
    private Button inscrireButton;

    @FXML
    private Label messageLabel;

    private final ServiceInscription service = new ServiceInscription();

    @FXML
    public void initialize() {
        inscrireButton.setOnAction(event -> inscrire());
    }

    private void inscrire() {
        try {
            String nom = nomField.getText();
            String prenom = prenomField.getText();
            String email = emailField.getText();
            String motDePasse = motDePasseField.getText();
            String confirmation = confirmationField.getText();
            int age = Integer.parseInt(ageField.getText());
            boolean handicape = handicapCheckBox.isSelected();

            Citoyen citoyen = service.inscrireCitoyen(
                    nom,
                    prenom,
                    email,
                    motDePasse,
                    confirmation,
                    age,
                    handicape
            );

            messageLabel.setText(
                    "Inscription réussie ! Bienvenue "
                            + citoyen.getPrenom() + " "
                            + citoyen.getNom()
            );

            messageLabel.setStyle("-fx-text-fill: green;");

        } catch (NumberFormatException e) {

            messageLabel.setText("Veuillez saisir un âge valide.");
            messageLabel.setStyle("-fx-text-fill: red;");

        } catch (Exception e) {

            messageLabel.setText(e.getMessage());
            messageLabel.setStyle("-fx-text-fill: red;");
        }
    }

    @FXML
    private void handleGoToConnexion() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/dourek/view/ConnexionView.fxml"
                    )
            );

            Parent root = loader.load();

            Stage stage = (Stage) inscrireButton
                    .getScene().getWindow();

            Scene scene = new Scene(root);

            stage.setScene(scene);
            stage.setTitle("DOUREK - Connexion");
            stage.setMaximized(true);
        } catch (IOException e) {
            messageLabel.setText(
                    "Erreur lors de l'ouverture de la page de connexion."
            );

            messageLabel.setStyle("-fx-text-fill: red;");
            e.printStackTrace();
        }
    }
}
