package dourek.controller;

import dourek.Service.ServiceService;
import dourek.model.service.Service;


import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import javafx.event.ActionEvent;

public class ServiceController {

    @FXML private TableView<Service> table;
    @FXML private TableColumn<Service, String> nomCol;
    @FXML private TextField nomField;
    @FXML private Label messageLabel;

    private final ServiceService serviceService = new ServiceService();

    @FXML
    public void initialize() {
        nomCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNom()));
        nomCol.prefWidthProperty().bind(table.widthProperty().subtract(2));

        // US-2.3 : le formulaire est pré-rempli quand on sélectionne un service
        table.getSelectionModel().selectedItemProperty().addListener((obs, ancien, s) -> {
            if (s != null) {
                nomField.setText(s.getNom());
            }
        });

        rafraichir();
    }

    // US-2.1
    @FXML
    private void ajouter() {
        try {
            serviceService.creer(new Service(0, nomField.getText()));
            terminer("Service ajouté.");
        } catch (RuntimeException e) {
            erreur(e);
        }
    }

    // US-2.3
    @FXML
    private void modifier() {
        try {
            serviceService.modifier(new Service(selection().getId(), nomField.getText()));
            terminer("Service modifié.");
        } catch (RuntimeException e) {
            erreur(e);
        }
    }

    // US-2.4 : confirmation avant suppression
    @FXML
    private void supprimer() {
        try {
            Service s = selection();
            Alert alerte = new Alert(Alert.AlertType.CONFIRMATION,
                    "Supprimer le service « " + s.getNom() + " » ?");
            if (alerte.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                serviceService.supprimer(s.getId());
                terminer("Service supprimé.");
            }
        } catch (RuntimeException e) {
            erreur(e);
        }
    }

    @FXML
    private void vider() {
        table.getSelectionModel().clearSelection();
        nomField.clear();
        messageLabel.setText("");
    }

    private Service selection() {
        Service s = table.getSelectionModel().getSelectedItem();
        if (s == null) {
            throw new IllegalStateException("Sélectionnez un service dans la liste.");
        }
        return s;
    }

    // US-2.2 : liste des services
    private void rafraichir() {
        table.getItems().setAll(serviceService.lister());
    }

    private void terminer(String message) {
        vider();
        rafraichir();
        messageLabel.setText(message);
        messageLabel.setStyle("-fx-text-fill: green;");
    }

    private void erreur(RuntimeException e) {
        messageLabel.setText(e.getMessage());
        messageLabel.setStyle("-fx-text-fill: red;");
    }

    @FXML
    private void ouvrirDashboard(ActionEvent event) {
        NavigationAdmin.ouvrir(event, "DashboardView.fxml");
    }

    @FXML
    private void handleTickets(ActionEvent event) {
        NavigationAdmin.ouvrir(event, "ListeTicketsView.fxml");
    }

    @FXML
    private void ouvrirGuichets(ActionEvent event) {
        NavigationAdmin.ouvrir(event, "GuichetView.fxml");
    }

    @FXML
    private void ouvrirAgents(ActionEvent event) {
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
