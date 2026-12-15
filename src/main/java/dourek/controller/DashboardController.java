package dourek.controller;

import dourek.Service.DashboardService;
import dourek.Service.Session;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.chart.*;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;

import java.sql.SQLException;
import java.util.Map;

public class DashboardController {

    @FXML private Label lblTotal;
    @FXML private Label lblAgents;
    @FXML private PieChart chartStatut;
    @FXML private BarChart<String, Number> chartService;
    @FXML private BarChart<String, Number> chartJour;

    private final DashboardService dashboardService = new DashboardService();

    // Une couleur par statut : on comprend l'état d'un coup d'œil.
    // Adaptez les noms à ceux de votre base.
    private static final Map<String, String> COULEURS_STATUT = Map.of(
            "EN_ATTENTE", "#f39c12",   // orange
            "EN_COURS",   "#3498db",   // bleu
            "TERMINE",    "#27ae60",   // vert
            "ANNULE",     "#e74c3c",   // rouge
            "ABSENT",     "#95a5a6"    // gris
    );
    private static final String COULEUR_DEFAUT = "#1f5d7a";

    // Palette pour les barres (une couleur par service / par jour)
    private static final String[] PALETTE = {
            "#1f5d7a", "#16a085", "#8e44ad", "#d35400", "#2980b9", "#c0392b", "#7f8c8d"
    };

    @FXML
    public void initialize() {
        try {
            lblTotal.setText("Total des tickets : " + dashboardService.totalTickets());
            lblAgents.setText("Agents actifs : " + dashboardService.agentsActifs());

            // Titres et axes : ce que mesure chaque graphique
            chartStatut.setTitle("Répartition des tickets par statut");
            chartStatut.setLegendVisible(true);
            chartStatut.setLabelsVisible(false);   // les infos sont dans la légende
            chartStatut.setAnimated(false);

            configurerBarres(chartService, "Tickets par service", "Service", "Nombre de tickets");
            configurerBarres(chartJour, "Tickets par jour", "Jour", "Nombre de tickets");

            remplirCamembert(dashboardService.ticketsParStatut());
            remplirBarres(chartService, dashboardService.ticketsParService());
            remplirBarres(chartJour, dashboardService.ticketsParJour());

        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR,
                    "Impossible de charger les statistiques : " + e.getMessage()).show();
        }
    }

    private void configurerBarres(BarChart<String, Number> g, String titre,
                                  String axeX, String axeY) {
        g.setTitle(titre);
        g.setAnimated(false);
        g.setLegendVisible(false);          // une seule série : légende inutile
        g.setCategoryGap(30);
        g.getXAxis().setLabel(axeX);
        g.getYAxis().setLabel(axeY);

        // Axe Y : nombres entiers uniquement (on ne compte pas 0,5 ticket)
        NumberAxis y = (NumberAxis) g.getYAxis();
        y.setTickUnit(1);
        y.setMinorTickVisible(false);
        y.setForceZeroInRange(true);
        y.setAutoRanging(true);
    }

    private void remplirCamembert(Map<String, Integer> donnees) {
        chartStatut.getData().clear();

        int total = donnees.values().stream().mapToInt(Integer::intValue).sum();

        for (Map.Entry<String, Integer> ligne : donnees.entrySet()) {
            int valeur = ligne.getValue();
            double pct = total == 0 ? 0 : valeur * 100.0 / total;
            // Le nom affiché dans la légende contient le nombre et le pourcentage
            String nom = String.format("%s : %d (%.0f%%)",
                    ligne.getKey().replace("_", " "), valeur, pct);
            chartStatut.getData().add(new PieChart.Data(nom, valeur));
        }

        // Les noeuds existent seulement après le rendu : on colore ensuite
        Platform.runLater(() -> {
            int i = 0;
            String[] statuts = donnees.keySet().toArray(new String[0]);
            for (PieChart.Data d : chartStatut.getData()) {
                String couleur = COULEURS_STATUT.getOrDefault(statuts[i], COULEUR_DEFAUT);
                d.getNode().setStyle("-fx-pie-color: " + couleur + ";");
                Tooltip.install(d.getNode(), new Tooltip(d.getName()));
                i++;
            }
            // La légende reprend les mêmes couleurs
            int j = 0;
            for (Node symbole : chartStatut.lookupAll(".chart-legend-item-symbol")) {
                if (j < statuts.length) {
                    symbole.setStyle("-fx-background-color: "
                            + COULEURS_STATUT.getOrDefault(statuts[j], COULEUR_DEFAUT) + ";");
                }
                j++;
            }
        });
    }

    private void remplirBarres(BarChart<String, Number> graphique, Map<String, Integer> donnees) {
        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        int i = 0;
        for (Map.Entry<String, Integer> ligne : donnees.entrySet()) {
            XYChart.Data<String, Number> data = new XYChart.Data<>(ligne.getKey(), ligne.getValue());
            final String couleur = PALETTE[i % PALETTE.length];
            // Le noeud de la barre est créé plus tard : on attend qu'il existe
            data.nodeProperty().addListener((obs, ancien, noeud) -> {
                if (noeud != null) {
                    noeud.setStyle("-fx-bar-fill: " + couleur + ";");
                    Tooltip.install(noeud, new Tooltip(
                            data.getXValue() + " : " + data.getYValue() + " ticket(s)"));
                }
            });
            serie.getData().add(data);
            i++;
        }
        graphique.getData().clear();
        graphique.getData().add(serie);
    }

    //  méthodes de navigation inchangées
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
    private void ouvrirAgents(ActionEvent event) {
        NavigationAdmin.ouvrir(event, "ListeAgentsView.fxml");
    }

    @FXML
    private void ouvrirProfil(ActionEvent event) {
        NavigationAdmin.ouvrir(event, "ProfilAdministrateurView.fxml");
    }
    @FXML
    private void actualiser() {
        initialize();
    }
    @FXML
    private void deconnecter(ActionEvent event) {
        Session.setEmailAdministrateurConnecte(null);
        NavigationAdmin.ouvrir(event, "ConnexionView.fxml");
    }
}