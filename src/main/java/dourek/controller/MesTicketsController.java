package dourek.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import dourek.model.ticket.Ticket;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import dourek.Service.ServiceTicket;
import dourek.model.utilisateur.Citoyen;

public class MesTicketsController {

    private final ServiceTicket serviceTicket = new ServiceTicket();

    // TEMPORAIRE : à remplacer par le citoyen connecté (Tasnim)
    private final Citoyen citoyenConnecte =
            new Citoyen(1, "Test", "test@dourek.tn", "test", 20, false);
    //Tableau
    @FXML private TableView<Ticket> ticketsTable;
    @FXML private TableColumn<Ticket, String> numeroColonne;
    @FXML private TableColumn<Ticket, String> serviceColonne;
    @FXML private TableColumn<Ticket, String> dateColonne;
    @FXML private TableColumn<Ticket, String> heureColonne;
    @FXML private TableColumn<Ticket, String> statutColonne;

    @FXML private Button annulerButton;
    @FXML private Label messageLabel;
    //Menu
    @FXML private Button menuReserverButton;
    @FXML private Button mesTicketsButton;
    @FXML private Button profilButton;
    @FXML private Button deconnexionButton;

    @FXML
    public void initialize() {
        //Menu
        menuReserverButton.setOnAction(event -> naviguer("TicketView.fxml"));
        profilButton.setOnAction(event -> naviguer("ProfilView.fxml"));
        deconnexionButton.setOnAction(event -> naviguer("ConnexionView.fxml"));


        //colonnes : quoi afficher dans chacune
        numeroColonne.setCellValueFactory(ligne ->
                new SimpleStringProperty(ligne.getValue().getNumero()));
        serviceColonne.setCellValueFactory(ligne ->
                new SimpleStringProperty(ligne.getValue().getService().getNom()));
        dateColonne.setCellValueFactory(ligne ->
                new SimpleStringProperty(ligne.getValue().getDateArrivee().toString()));
        heureColonne.setCellValueFactory(ligne ->
                new SimpleStringProperty(ligne.getValue().getHeureArrivee().toString()));
        statutColonne.setCellValueFactory(ligne ->
                new SimpleStringProperty(ligne.getValue().getStatut().name()));
        chargerTickets();

    }
    private void chargerTickets() {
        try {
            ticketsTable.getItems().setAll(
                    serviceTicket.consulterTickets(citoyenConnecte));
        } catch (RuntimeException e) {
            afficherErreur(e.getMessage());
        }
    }

    private void afficherErreur(String texte) {
        messageLabel.setText(texte);
        messageLabel.setStyle("-fx-text-fill: red;");
    }

    //change la page affichée dans la fenêtre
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