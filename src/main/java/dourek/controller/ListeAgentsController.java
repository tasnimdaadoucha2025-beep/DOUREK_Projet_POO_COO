
package dourek.controller;

import dourek.Service.ServiceAgent;
import dourek.model.utilisateur.Agent;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.fxml.FXML;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.SimpleStringProperty;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javafx.event.ActionEvent;

public class ListeAgentsController {

    @FXML
    private Button ajouterAgentButton;

    @FXML
    private TableView<Agent> tableAgents;

    @FXML
    private TableColumn<Agent, Number> colId;

    @FXML
    private TableColumn<Agent, String> colNom;

    @FXML
    private TableColumn<Agent, String> colEmail;

    @FXML
    private TableColumn<Agent, String> colRole;

    @FXML
    private Label messageLabel;

    private ServiceAgent serviceAgent = new ServiceAgent();

    @FXML
    public void initialize() {

        // Association des colonnes avec les attributs de Agent

        colId.setCellValueFactory(
                new PropertyValueFactory<>("id")
        );

        colNom.setCellValueFactory(
                new PropertyValueFactory<>("nom")
        );

        colEmail.setCellValueFactory(
                new PropertyValueFactory<>("email")
        );

        // Tous les objets dans ce tableau sont des agents
        colRole.setCellValueFactory(
                data -> new SimpleStringProperty("AGENT")
        );

        // Chargement des agents depuis la base de données
        chargerAgents();
    }

    public void chargerAgents() {

        try {

            List<Agent> liste = serviceAgent.afficherAgents();

            ObservableList<Agent> agents =
                    FXCollections.observableArrayList(liste);

            tableAgents.setItems(agents);

            messageLabel.setText(
                    agents.size() + " agent(s) trouvé(s)."
            );

        } catch (SQLException e) {

            messageLabel.setText(
                    "Erreur lors du chargement des agents : "
                            + e.getMessage()
            );

            e.printStackTrace();
        }
    }

    @FXML
    public void handleAjouterAgent() {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/dourek/view/AjouterAgentView.fxml")
            );

            Scene scene = new Scene(loader.load());

            Stage stage = (Stage) tableAgents.getScene().getWindow();

            stage.setScene(scene);
            stage.setTitle("Créer un agent");

        } catch (IOException e) {

            messageLabel.setText("Erreur lors de l'ouverture du formulaire.");
            e.printStackTrace();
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
    private void handleTickets(ActionEvent event) {
        NavigationAdmin.ouvrir(event, "ListeTicketsView.fxml");
    }

    @FXML
    private void ouvrirGuichets(ActionEvent event) {
        NavigationAdmin.ouvrir(event, "GuichetView.fxml");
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
