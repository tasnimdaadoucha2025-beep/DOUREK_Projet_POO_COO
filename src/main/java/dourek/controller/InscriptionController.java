
package dourek.controller;

import dourek.Service.ServiceInscription;
import dourek.model.utilisateur.Citoyen;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class InscriptionController {

    @FXML
    private TextField nomField;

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
            // Récupérer les informations du formulaire
            String nom = nomField.getText();
            String email = emailField.getText();
            String motDePasse = motDePasseField.getText();
            String confirmation = confirmationField.getText();
            int age = Integer.parseInt(ageField.getText());
            boolean handicape = handicapCheckBox.isSelected();

            // Appeler le service d'inscription
            Citoyen citoyen = service.inscrireCitoyen(
                    nom,
                    email,
                    motDePasse,
                    confirmation,
                    age,
                    handicape
            );

            messageLabel.setText(
                    "Inscription réussie ! Bienvenue " + citoyen.getNom()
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
}
