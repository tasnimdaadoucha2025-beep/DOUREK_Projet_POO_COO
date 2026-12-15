package dourek.controller;

import dourek.Service.ServiceTicketAdmin;
import dourek.Service.ServiceTicketAdmin.GuichetChoix;
import dourek.Service.ServiceTicketAdmin.LigneTicketAdmin;
import dourek.Service.ServiceTicketAdmin.ServiceChoix;

import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.stage.Stage;
import java.io.IOException;

public class AdminTicketsController {

    private final ServiceTicketAdmin service = new ServiceTicketAdmin();

    @FXML private ComboBox<ServiceChoix> serviceFiltre;
    @FXML private ComboBox<GuichetChoix> guichetFiltre;
    @FXML private TableView<LigneTicketAdmin> table;
    @FXML private TableColumn<LigneTicketAdmin, String> numeroCol, citoyenCol,
            serviceCol, dateCol, heureCol, statutCol;
    @FXML private Label messageLabel;

    @FXML
    public void initialize() {
        numeroCol.setCellValueFactory(l -> new SimpleStringProperty(l.getValue().numero()));
        citoyenCol.setCellValueFactory(l -> new SimpleStringProperty(l.getValue().citoyen()));
        serviceCol.setCellValueFactory(l -> new SimpleStringProperty(l.getValue().service()));
        dateCol.setCellValueFactory(l -> new SimpleStringProperty(l.getValue().date()));
        heureCol.setCellValueFactory(l -> new SimpleStringProperty(l.getValue().heure()));
        statutCol.setCellValueFactory(l -> new SimpleStringProperty(l.getValue().statut()));

        serviceFiltre.getItems().add(new ServiceChoix(0, "Tous les services"));
        guichetFiltre.getItems().add(new GuichetChoix(0, "Tous les guichets", 0));
        try {
            serviceFiltre.getItems().addAll(service.listerServices());
            guichetFiltre.getItems().addAll(service.listerGuichets());
        } catch (RuntimeException e) {
            messageLabel.setText(e.getMessage());
        }
        serviceFiltre.getSelectionModel().selectFirst();
        guichetFiltre.getSelectionModel().selectFirst();

        serviceFiltre.setOnAction(e -> charger());
        guichetFiltre.setOnAction(e -> charger());
        charger();
    }

    @FXML
    private void charger() {
        int serviceId = serviceFiltre.getValue().id();
        int serviceDuGuichet = guichetFiltre.getValue().serviceId();
        try {
            table.getItems().setAll(service.listerTous().stream()
                    .filter(t -> serviceId == 0 || t.serviceId() == serviceId)
                    .filter(t -> serviceDuGuichet == 0 || t.serviceId() == serviceDuGuichet)
                    .toList());
            messageLabel.setText("");
        } catch (RuntimeException e) {
            messageLabel.setText(e.getMessage());
        }
    }

    public void ouvrirDashboard(ActionEvent actionEvent) {
        try {
            // Charger la page Dashboard
            Parent root = FXMLLoader.load(
                    getClass().getResource("/dourek/view/AdminDashboard.fxml")
            );

            // Récupérer la fenêtre actuelle
            Stage stage = (Stage) ((Node) actionEvent.getSource())
                    .getScene().getWindow();

            // Remplacer la page actuelle par le Dashboard
            stage.getScene().setRoot(root);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    @FXML
    public void ouvrirAgents(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(
                    getClass().getResource("/dourek/view/ListeAgentsView.fxml")
            );

            Stage stage = (Stage) ((Node) event.getSource())
                    .getScene().getWindow();

            stage.getScene().setRoot(root);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    @FXML
    public void deconnecter(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(
                    getClass().getResource("/dourek/view/ConnexionView.fxml")
            );

            Stage stage = (Stage) ((Node) event.getSource())
                    .getScene().getWindow();

            stage.getScene().setRoot(root);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
