package dourek.controller;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.stage.Stage;
import java.io.IOException;
import dourek.Service.DashboardService;

import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;

import java.sql.SQLException;
import java.util.Map;

public class DashboardController {

    // Ces éléments sont dessinés dans le fichier FXML, le @FXML les relie à ce code grâce à leur nom.
    @FXML private Label lblTotal;
    @FXML private Label lblAgents;
    @FXML private PieChart chartStatut;
    @FXML private BarChart<String, Number> chartService;
    @FXML private BarChart<String, Number> chartJour;

    // On crée l'objet qui va chercher les chiffres dans la base.
    private final DashboardService dashboardService = new DashboardService();

    // JavaFX appelle cette méthode toute seule quand l'écran s'ouvre, et elle remplit tout l'écran.
    @FXML
    public void initialize() {
        try {
            lblTotal.setText("Total des tickets : " + dashboardService.totalTickets());
            lblAgents.setText("Agents actifs : " + dashboardService.agentsActifs());

            remplirCamembert(dashboardService.ticketsParStatut());
            remplirBarres(chartService, dashboardService.ticketsParService());
            remplirBarres(chartJour, dashboardService.ticketsParJour());

        } catch (SQLException e) {
            // Si la base pose problème, on affiche une fenêtre d'erreur au lieu de planter.
            new Alert(Alert.AlertType.ERROR,
                    "Impossible de charger les statistiques : " + e.getMessage()).show();
        }
    }

    // Vide le camembert puis y ajoute une part pour chaque statut.
    private void remplirCamembert(Map<String, Integer> donnees) {
        chartStatut.getData().clear();
        for (Map.Entry<String, Integer> ligne : donnees.entrySet()) {
            chartStatut.getData().add(new PieChart.Data(ligne.getKey(), ligne.getValue()));
        }
    }

    // Vide un graphique en barres puis y ajoute une barre pour chaque ligne de la Map.
    private void remplirBarres(BarChart<String, Number> graphique, Map<String, Integer> donnees) {
        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        for (Map.Entry<String, Integer> ligne : donnees.entrySet()) {
            serie.getData().add(new XYChart.Data<>(ligne.getKey(), ligne.getValue()));
        }
        graphique.getData().clear();
        graphique.getData().add(serie);
    }

    @FXML
    private void handleTickets(ActionEvent event) {
        NavigationAdmin.ouvrir(event, "ListeTicketsView.fxml");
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
    @FXML
    private void actualiser() {
        initialize();
    }
}
