package dourek.controller;

import dourek.Service.ServiceTicketAgent;
import dourek.Service.ServiceTicketAgent.GuichetAgent;
import dourek.Service.ServiceTicketAgent.LigneTicketAgent;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

public class MesTicketsAgentController {

    private final ServiceTicketAgent service = new ServiceTicketAgent();

    @FXML private Label guichetLabel;
    @FXML private Label messageLabel;
    @FXML private ComboBox<String> statutFiltre;
    @FXML private DatePicker dateFiltre;
    @FXML private TableView<LigneTicketAgent> table;
    @FXML private TableColumn<LigneTicketAgent, String> numeroCol, citoyenCol,
            dateCol, heureCol, statutCol;
    @FXML private TableColumn<LigneTicketAgent, Void> actionCol;

    private String emailConnecte;
    private GuichetAgent guichet;

    // libellé affiché -> valeur en base (null = tous)
    private final Map<String, String> statuts = new LinkedHashMap<>();

    @FXML
    public void initialize() {
        statuts.put("Tous", null);
        statuts.put("En attente", "EN_ATTENTE");
        statuts.put("Appelé", "APPELE");
        statuts.put("En cours", "EN_COURS");
        statuts.put("Terminé", "CLOTURE");
        statuts.put("Annulé", "ANNULE");
        statuts.put("Absent", "ABSENT");
        statutFiltre.getItems().addAll(statuts.keySet());
        statutFiltre.setValue("En attente");   // par défaut : les tickets à servir

        numeroCol.setCellValueFactory(l -> new SimpleStringProperty(l.getValue().numero()));
        citoyenCol.setCellValueFactory(l -> new SimpleStringProperty(l.getValue().citoyen()));
        dateCol.setCellValueFactory(l -> new SimpleStringProperty(l.getValue().date()));
        heureCol.setCellValueFactory(l -> new SimpleStringProperty(l.getValue().heure()));
        statutCol.setCellValueFactory(l -> new SimpleStringProperty(libelleStatut(l.getValue().statut())));
        configurerColonneActions();

        statutFiltre.setOnAction(e -> charger());
        dateFiltre.setOnAction(e -> charger());
    }

    // Appelé depuis ProfilAgentController
    public void setEmailConnecte(String email) {
        this.emailConnecte = email;
        try {
            guichet = service.trouverGuichet(email);
        } catch (RuntimeException e) {
            erreur(e.getMessage());
            return;
        }
        if (guichet == null) {
            guichetLabel.setText("Aucun guichet affecté");
            erreur("Aucun guichet ne vous est affecté. Contactez l'administrateur.");
            return;
        }
        guichetLabel.setText("Guichet " + guichet.libelle() + "  |  Service : " + guichet.serviceNom());
        charger();
    }

    private void charger() {
        if (guichet == null) return;
        String statut = statuts.get(statutFiltre.getValue());
        String date = dateFiltre.getValue() == null ? null : dateFiltre.getValue().toString();
        try {
            table.getItems().setAll(service.listerTickets(guichet, statut, date));
            messageLabel.setText("");
        } catch (RuntimeException e) {
            erreur(e.getMessage());
        }
    }

    @FXML
    private void reinitialiserFiltres() {
        statutFiltre.setValue("En attente");
        dateFiltre.setValue(null);
        charger();
    }

    // Boutons « Terminé » et « Absent » sur chaque ligne encore active
    private void configurerColonneActions() {
        actionCol.setCellFactory(col -> new TableCell<>() {
            private final Button terminer = new Button("Terminé");
            private final Button absent = new Button("Absent");
            private final HBox box = new HBox(8, terminer, absent);

            {
                box.setAlignment(Pos.CENTER);
                terminer.setStyle("-fx-background-color: #28A745; -fx-text-fill: white; -fx-cursor: hand;");
                absent.setStyle("-fx-background-color: #D9534F; -fx-text-fill: white; -fx-cursor: hand;");
                terminer.setOnAction(e -> traiter(getTableView().getItems().get(getIndex()), true));
                absent.setOnAction(e -> traiter(getTableView().getItems().get(getIndex()), false));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getIndex() < 0 || getIndex() >= getTableView().getItems().size()) {
                    setGraphic(null);
                    return;
                }
                String s = getTableView().getItems().get(getIndex()).statut();
                boolean actif = s.equals("EN_ATTENTE") || s.equals("APPELE") || s.equals("EN_COURS");
                setGraphic(actif ? box : null);
            }
        });
    }

    private void traiter(LigneTicketAgent ticket, boolean terminer) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmation");
        confirmation.setHeaderText(null);
        confirmation.setContentText((terminer ? "Marquer le ticket " : "Déclarer absent le ticket ")
                + ticket.numero() + (terminer ? " comme terminé ?" : " ?"));
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        try {
            if (terminer) service.cloturer(guichet, ticket.id());
            else service.declarerAbsent(guichet, ticket.id());
            succes("Ticket " + ticket.numero() + (terminer ? " terminé." : " déclaré absent."));
        } catch (RuntimeException e) {
            erreur(e.getMessage());
        }
        charger();
    }

    // Navigation
    @FXML
    private void ouvrirProfil() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/dourek/view/ProfilAgentView.fxml"));
            Parent root = loader.load();
            ProfilAgentController controller = loader.getController();
            controller.setEmailConnecte(emailConnecte);
            table.getScene().setRoot(root);
        } catch (IOException e) {
            erreur("Impossible d'ouvrir le profil : " + e.getMessage());
        }
    }

    @FXML
    private void deconnexion() {
        try {
            Parent root = FXMLLoader.load(
                    getClass().getResource("/dourek/view/ConnexionView.fxml"));
            table.getScene().setRoot(root);
        } catch (IOException e) {
            erreur("Impossible de revenir à la connexion : " + e.getMessage());
        }
    }

    private String libelleStatut(String statut) {
        for (Map.Entry<String, String> e : statuts.entrySet()) {
            if (statut.equals(e.getValue())) return e.getKey();
        }
        return statut;
    }

    private void erreur(String m) {
        messageLabel.setText(m);
        messageLabel.setStyle("-fx-text-fill: #D9534F; -fx-font-size: 14px;");
    }

    private void succes(String m) {
        messageLabel.setText(m);
        messageLabel.setStyle("-fx-text-fill: #28A745; -fx-font-size: 14px;");
    }
}