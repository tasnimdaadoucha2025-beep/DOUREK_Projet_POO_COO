package dourek.controller;

import dourek.Service.Session;
import dourek.model.utilisateur.Citoyen;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class ProfilController {

    // Informations du citoyen
    @FXML private Label nomLabel;
    @FXML private Label prenomLabel;
    @FXML private Label emailLabel;
    @FXML private Label ageLabel;
    @FXML private Label handicapLabel;
    @FXML private Label messageLabel;

    // Menu
    @FXML private Button menuReserverButton;
    @FXML private Button mesTicketsButton;
    @FXML private Button deconnexionButton;

    @FXML
    public void initialize() {
        menuReserverButton.setOnAction(event -> naviguer("TicketView.fxml"));
        mesTicketsButton.setOnAction(event -> naviguer("MesTicketsView.fxml"));
        deconnexionButton.setOnAction(event -> {
            Session.setCitoyenConnecte(null);
            naviguer("ConnexionView.fxml");
        });
        afficherProfil();
    }

    private void afficherProfil() {
        Citoyen citoyen=Session.getCitoyenConnecte();
        if (citoyen==null) {
            messageLabel.setText("Aucun citoyen connecté !");
            return;
        }
        nomLabel.setText(citoyen.getNom());
        prenomLabel.setText(citoyen.getPrenom());
        emailLabel.setText(citoyen.getEmail());
        ageLabel.setText(citoyen.getAge()+" ans");
        handicapLabel.setText(citoyen.isHandicape() ? "Oui" : "Non");
    }

    private void naviguer(String fichierFxml) {
        try {
            Parent root=FXMLLoader.load(
                    getClass().getResource("/dourek/view/" + fichierFxml));
            Stage fenetre=(Stage) menuReserverButton.getScene().getWindow();
            fenetre.setScene(new Scene(root));
        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Impossible d'ouvrir la page.");
        }
    }
}