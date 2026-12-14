package dourek.controller;
import dourek.Service.ServiceTicket;
import dourek.model.service.Service;
import dourek.model.ticket.Ticket;
import dourek.model.utilisateur.Citoyen;



import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.LocalTime;

import dourek.Service.Session;

public class TicketController {

    private final ServiceTicket serviceTicket = new ServiceTicket();

    // TEMPORAIRE : à remplacer par le citoyen connecté (Tasnim)
    //private final Citoyen citoyenConnecte=new Citoyen(1, "Test", "test@dourek.tn", "test", 20, false);

    // Le citoyen connecté, gardé par la Session
    private final Citoyen citoyenConnecte=Session.getCitoyenConnecte();
    // ===== Formulaire =====
    @FXML private ComboBox<Service> serviceComboBox;
    @FXML private DatePicker dateArriveePicker;
    @FXML private ComboBox<LocalTime> heureComboBox;
    @FXML private Button reserverButton;
    @FXML private Label messageLabel;

    // ===== Confirmation =====
    @FXML private VBox confirmationBox;
    @FXML private Label numeroLabel;
    @FXML private Label guichetLabel;
    @FXML private Label statutLabel;
    @FXML private Label positionLabel;

    // ===== Menu =====
    @FXML private Button menuReserverButton;
    @FXML private Button mesTicketsButton;
    @FXML private Button profilButton;
    @FXML private Button deconnexionButton;

    @FXML
    public void initialize() {
        // Boutons
        reserverButton.setOnAction(event -> reserver());
        mesTicketsButton.setOnAction(event -> naviguer("MesTicketsView.fxml"));
        profilButton.setOnAction(event -> naviguer("ProfilView.fxml"));
        deconnexionButton.setOnAction(event -> {
            Session.setCitoyenConnecte(null);
            naviguer("ConnexionView.fxml");});

        //temporaire:à remplacer par la liste d'Eya
        serviceComboBox.getItems().addAll(
                new Service(1, "Passeport"),
                new Service(2, "Carte d'identité"),
                new Service(3, "Acte de naissance")
        );
        // Heures : de 08:00 à 16:50, toutes les 10 minutes
        for (LocalTime h = LocalTime.of(8, 0); h.getHour() < 17; h = h.plusMinutes(10)) {
            heureComboBox.getItems().add(h);
        }

        // Calendrier : les jours passés sont grisés
        dateArriveePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isBefore(LocalDate.now()));
            }
        });
    }

    private void reserver() {
        Service serviceChoisi = serviceComboBox.getValue();
        LocalDate dateArrivee=dateArriveePicker.getValue();

        if (serviceChoisi==null) {
            afficherErreur("Veuillez choisir un service.");
            return;
        }

        if (dateArrivee==null) {
            afficherErreur("Veuillez choisir une date d'arrivée.");
            return;
        }

        if (dateArrivee.isBefore(LocalDate.now())) {
            afficherErreur("La date ne peut pas être dans le passé.");
            return;
        }

        LocalTime heureArrivee = heureComboBox.getValue();
        if (heureArrivee == null) {
            afficherErreur("Veuillez choisir une heure.");
            return;
        }

        messageLabel.setText("");

        try {
            // 1. Enregistrer le ticket
            Ticket ticket = serviceTicket.reserverTicket(citoyenConnecte, serviceChoisi, dateArrivee, heureArrivee);

            // 2. Afficher la confirmation
            numeroLabel.setText(ticket.getNumero());
            guichetLabel.setText("Guichet : " + serviceTicket.guichetDuTicket(ticket));
            statutLabel.setText("Statut : en attente");
            int position = serviceTicket.calculerPosition(ticket);
            int attente = (position - 1) * 10;   // 10 minutes par personne avant toi
            positionLabel.setText("Heure : " + ticket.getHeureArrivee()
                    + "\nPosition : " + position
                    + "\nAttente estimée : " + attente + " min");
            confirmationBox.setVisible(true);
            confirmationBox.setManaged(true);
        } catch (RuntimeException e) {
            afficherErreur(e.getMessage());
        }
    }

    private void afficherErreur(String texte) {
        messageLabel.setText(texte);
        messageLabel.setStyle("-fx-text-fill: red;");
    }

    // Change la page affichée dans la fenêtre
    private void naviguer(String fichierFxml) {
        try {
            Parent root=FXMLLoader.load(getClass().getResource("/dourek/view/" + fichierFxml));
            Stage fenetre=(Stage) reserverButton.getScene().getWindow();
            fenetre.setScene(new Scene(root));
        } catch (Exception e) {
            e.printStackTrace();
            afficherErreur("Impossible d'ouvrir la page.");
        }
    }
}