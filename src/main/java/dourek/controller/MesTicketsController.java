package dourek.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class MesTicketsController {

    @FXML private Label messageLabel;

    // ===== Menu =====
    @FXML private Button menuReserverButton;
    @FXML private Button mesTicketsButton;
    @FXML private Button profilButton;
    @FXML private Button deconnexionButton;

    @FXML
    public void initialize() {
        // Menu
        menuReserverButton.setOnAction(event -> naviguer("TicketView.fxml"));
        profilButton.setOnAction(event -> naviguer("ProfilView.fxml"));
        deconnexionButton.setOnAction(event -> naviguer("ConnexionView.fxml"));
    }

    private void afficherErreur(String texte) {
        messageLabel.setText(texte);
        messageLabel.setStyle("-fx-text-fill: red;");
    }

    // Change la page affichée dans la fenêtre
    private void naviguer(String fichierFxml) {
        try {
            Parent root = FXMLLoader.load(
                    getClass().getResource("/dourek/view/" + fichierFxml));
            Stage fenetre = (Stage) menuReserverButton.getScene().getWindow();
            fenetre.setScene(new Scene(root));
        } catch (Exception e) {
            e.printStackTrace();
            afficherErreur("Impossible d'ouvrir la page.");
        }
    }
}