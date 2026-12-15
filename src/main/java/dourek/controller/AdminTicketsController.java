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

        if (serviceFiltre.getValue() == null ||
                guichetFiltre.getValue() == null) {
            return;
        }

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

    @FXML
    private void ouvrirDashboard(ActionEvent event) {
        NavigationAdmin.ouvrir(event, "DashboardView.fxml");
    }
    @FXML
    private void ouvrirServices(ActionEvent event) {
        NavigationAdmin.ouvrir(event, "ServiceView.fxml");
    }

    @FXML
    private void ouvrirGuichets(ActionEvent event) {
        NavigationAdmin.ouvrir(event, "GuichetView.fxml");
    }
    @FXML
    private void ouvrirAgent(ActionEvent event) {
        NavigationAdmin.ouvrir(event, "ListeAgentsView.fxml");
    }
    @FXML
    private void ouvrirProfil(ActionEvent event) {
        NavigationAdmin.ouvrir(event, "ProfilAdministrateurView.fxml");
    }
    @FXML
    private void deconnecter(ActionEvent event) {
        NavigationAdmin.ouvrir(event, "ConnexionView.fxml");
    }
}
