package dourek.controller;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.stage.Stage;
import java.io.IOException;
import dourek.Service.ServiceGuichet;
import dourek.model.guichet.Guichet;
import dourek.model.guichet.Guichet.Option;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;

import java.io.IOException;

public class GuichetController {

    @FXML private TableView<Guichet> table;
    @FXML private TableColumn<Guichet, String> numeroCol;
    @FXML private TableColumn<Guichet, String> nomCol;
    @FXML private TableColumn<Guichet, String> serviceCol;
    @FXML private TableColumn<Guichet, String> agentCol;
    @FXML private TextField numeroField;
    @FXML private TextField nomField;
    @FXML private ComboBox<Option> serviceBox;
    @FXML private ComboBox<Option> agentBox;
    @FXML private Label messageLabel;
    @FXML private TextField rechercheField;

    private final ServiceGuichet service = new ServiceGuichet();

    @FXML
    public void initialize() {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        serviceBox.getItems().setAll(service.listerServices());
        agentBox.getItems().setAll(service.listerAgents());

        numeroCol.setCellValueFactory(c ->
                new SimpleStringProperty(String.valueOf(c.getValue().getNumero())));
        nomCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNom()));
        serviceCol.setCellValueFactory(c -> new SimpleStringProperty(
                libelle(serviceBox, c.getValue().getServiceId())));
        agentCol.setCellValueFactory(c -> new SimpleStringProperty(
                libelle(agentBox, c.getValue().getAgentId())));

        // Un clic sur une ligne pré-remplit le formulaire
        table.getSelectionModel().selectedItemProperty().addListener((_, _, g) -> {
            if (g != null) {
                numeroField.setText(String.valueOf(g.getNumero()));
                nomField.setText(g.getNom());
                serviceBox.setValue(trouver(serviceBox, g.getServiceId()));
                agentBox.setValue(trouver(agentBox, g.getAgentId()));
            }
        });

        // La liste se filtre pendant la saisie
        rechercheField.textProperty().addListener((_, _, _) -> rafraichir());

        rafraichir();
    }

    @FXML
    private void ouvrirDashboard() {
        try {
            Parent vue = FXMLLoader.load(
                    getClass().getResource("/dourek/view/DashboardView.fxml"));
            table.getScene().setRoot(vue);
        } catch (IOException | RuntimeException e) {
            messageLabel.setText("Impossible d'ouvrir le dashboard.");
            messageLabel.setStyle("-fx-text-fill: red;");
        }
    }

    @FXML
    private void ajouter() {
        try {
            service.creer(lireFormulaire(0));
            terminer("Guichet ajouté.");
        } catch (RuntimeException e) {
            erreur(e);
        }
    }

    @FXML
    private void modifier() {
        try {
            service.modifier(lireFormulaire(selection().getId()));
            terminer("Guichet modifié.");
        } catch (RuntimeException e) {
            erreur(e);
        }
    }

    @FXML
    private void supprimer() {
        try {
            Guichet g = selection();
            Alert alerte = new Alert(Alert.AlertType.CONFIRMATION,
                    "Supprimer le guichet " + g.getNumero() + " ?");
            if (alerte.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                service.supprimer(g.getId());
                terminer("Guichet supprimé.");
            }
        } catch (RuntimeException e) {
            erreur(e);
        }
    }

    @FXML
    private void vider() {
        table.getSelectionModel().clearSelection();
        numeroField.clear();
        nomField.clear();
        serviceBox.setValue(null);
        agentBox.setValue(null);
        messageLabel.setText("");
    }

    private Guichet lireFormulaire(int id) {
        int numero;
        try {
            numero = Integer.parseInt(numeroField.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Veuillez saisir un numéro valide.");
        }
        Option s = serviceBox.getValue();
        Option a = agentBox.getValue();
        return new Guichet(id, numero, nomField.getText(),
                s == null ? 0 : s.id(), a == null ? 0 : a.id());
    }

    private Guichet selection() {
        Guichet g = table.getSelectionModel().getSelectedItem();
        if (g == null) {
            throw new IllegalStateException("Sélectionnez un guichet dans la liste.");
        }
        return g;
    }

    private Option trouver(ComboBox<Option> box, int id) {
        return box.getItems().stream().filter(o -> o.id() == id).findFirst().orElse(null);
    }

    private String libelle(ComboBox<Option> box, int id) {
        Option o = trouver(box, id);
        return o == null ? "" : o.libelle();
    }

    private void rafraichir() {
        String mot = rechercheField.getText().trim().toLowerCase();
        table.getItems().setAll(service.lister().stream()
                .filter(g -> (g.getNumero() + " " + g.getNom() + " "
                        + libelle(serviceBox, g.getServiceId()) + " "
                        + libelle(agentBox, g.getAgentId()))
                        .toLowerCase().contains(mot))
                .toList());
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
    private void handleTickets(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(
                    getClass().getResource("/dourek.view/AdminTicketsView.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.getScene().setRoot(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}