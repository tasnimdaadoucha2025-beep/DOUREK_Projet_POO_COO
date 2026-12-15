package dourek.controller;

import dourek.Service.DashboardService;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.util.Duration;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DashboardController {

    // ---- Éléments du FXML ----
    @FXML private Label lblTotal;
    @FXML private Label lblAgents;
    @FXML private Label lblEnAttente;
    @FXML private Label lblTaux;

    @FXML private PieChart chartStatut;
    @FXML private BarChart<String, Number> chartService;
    @FXML private BarChart<String, Number> chartJour;

    @FXML private VBox legendeStatut;
    @FXML private Label lblInsightStatut;
    @FXML private Label lblInsightService;
    @FXML private Label lblInsightJour;

    private final DashboardService dashboardService = new DashboardService();

    private static final String TEXTE = "#1F2D3A";

    // ---- Statuts : les clés sont celles de la base (CHECK de la table ticket) ----
    private static final List<String> ORDRE_STATUT =
            List.of("EN_ATTENTE", "APPELE", "EN_COURS", "CLOTURE", "ANNULE", "ABSENT");

    private static final Map<String, String> COULEURS_STATUT = Map.of(
            "EN_ATTENTE", "#F39C12",   // orange : ça attend
            "APPELE",     "#8E44AD",   // violet : appelé au guichet
            "EN_COURS",   "#3498DB",   // bleu   : en traitement
            "CLOTURE",    "#27AE60",   // vert   : terminé
            "ANNULE",     "#E74C3C",   // rouge  : annulé
            "ABSENT",     "#95A5A6"    // gris   : n'est pas venu
    );

    private static final Map<String, String> LIBELLES_STATUT = Map.of(
            "EN_ATTENTE", "En attente",
            "APPELE",     "Appelé au guichet",
            "EN_COURS",   "En cours de traitement",
            "CLOTURE",    "Terminé",
            "ANNULE",     "Annulé",
            "ABSENT",     "Citoyen absent"
    );

    private static final String COULEUR_DEFAUT = "#245B78";

    // Une couleur par service
    private static final String[] PALETTE = {
            "#245B78", "#16A085", "#8E44AD", "#D35400",
            "#2980B9", "#C0392B", "#27AE60", "#F39C12"
    };
    private static final String COULEUR_JOUR = "#3A8DB5";
    private static final String COULEUR_JOUR_MAX = "#E67E22";   // jour le plus chargé

    private static final DateTimeFormatter JOUR_COURT =
            DateTimeFormatter.ofPattern("EEE dd/MM", Locale.FRENCH);
    private static final DateTimeFormatter JOUR_LONG =
            DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRENCH);

    /** Une barre : texte sous la barre, texte au survol, valeur, couleur. */
    private record Barre(String etiquette, String infobulle, int valeur, String couleur) { }

    // =================================================================== INIT

    @FXML
    public void initialize() {
        try {
            Map<String, Integer> parStatut = dashboardService.ticketsParStatut();
            int total = dashboardService.totalTickets();

            // Cartes de chiffres (le titre est déjà dans le FXML)
            lblTotal.setText(String.valueOf(total));
            lblAgents.setText(String.valueOf(dashboardService.agentsActifs()));
            int enAttente = parStatut.getOrDefault("EN_ATTENTE", 0);
            int termines = parStatut.getOrDefault("CLOTURE", 0);
            lblEnAttente.setText(String.valueOf(enAttente));
            lblTaux.setText(total == 0 ? "0 %" : String.format("%.0f %%", termines * 100.0 / total));

            // Camembert
            chartStatut.setTitle(null);
            chartStatut.setLegendVisible(false);   // légende construite à la main
            chartStatut.setLabelsVisible(false);
            chartStatut.setAnimated(false);
            chartStatut.setStartAngle(90);
            remplirCamembert(parStatut);

            // Barres par service (triées du plus demandé au moins demandé)
            configurerBarres(chartService, "Service", "Nombre de tickets");
            remplirBarres(chartService, barresServices(dashboardService.ticketsParService()),
                    total, lblInsightService, "Service le plus demandé", "service");

            // Barres par jour
            configurerBarres(chartJour, "Date d'arrivée", "Nombre de tickets");
            remplirBarres(chartJour, barresJours(dashboardService.ticketsParJour()),
                    total, lblInsightJour, "Jour le plus chargé", "jour");

        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR,
                    "Impossible de charger les statistiques : " + e.getMessage()).show();
        }
    }

    // ============================================================== CAMEMBERT

    private void remplirCamembert(Map<String, Integer> donnees) {
        chartStatut.getData().clear();
        legendeStatut.getChildren().clear();

        int somme = donnees.values().stream().mapToInt(Integer::intValue).sum();
        if (somme == 0) {
            lblInsightStatut.setText("Aucun ticket pour le moment.");
            return;
        }

        // Ordre logique : attente -> appelé -> en cours -> terminé -> annulé -> absent
        List<String> cles = new ArrayList<>();
        for (String c : ORDRE_STATUT) {
            if (donnees.getOrDefault(c, 0) > 0) cles.add(c);
        }
        for (String c : donnees.keySet()) {
            if (!cles.contains(c) && donnees.get(c) > 0) cles.add(c);
        }

        for (String cle : cles) {
            int valeur = donnees.get(cle);
            String libelle = LIBELLES_STATUT.getOrDefault(cle, cle.replace("_", " "));
            String couleur = COULEURS_STATUT.getOrDefault(cle, COULEUR_DEFAUT);
            double pct = valeur * 100.0 / somme;

            chartStatut.getData().add(new PieChart.Data(libelle, valeur));

            Region pastille = new Region();
            pastille.setMinSize(14, 14);
            pastille.setMaxSize(14, 14);
            pastille.setStyle("-fx-background-color: " + couleur + "; -fx-background-radius: 4;");
            Label texte = new Label(String.format("%s : %d ticket(s) (%.0f %%)", libelle, valeur, pct));
            texte.setStyle("-fx-font-size: 13px; -fx-text-fill: " + TEXTE + ";");
            HBox rang = new HBox(8, pastille, texte);
            rang.setAlignment(Pos.CENTER_LEFT);
            legendeStatut.getChildren().add(rang);
        }

        // Les parts du camembert sont créées au rendu : on les colore ensuite
        Platform.runLater(() -> {
            int i = 0;
            for (PieChart.Data d : chartStatut.getData()) {
                if (d.getNode() != null && i < cles.size()) {
                    String cle = cles.get(i);
                    d.getNode().setStyle("-fx-pie-color: "
                            + COULEURS_STATUT.getOrDefault(cle, COULEUR_DEFAUT)
                            + "; -fx-border-color: white; -fx-border-width: 2;");
                    infobulle(d.getNode(), String.format("%s : %d ticket(s) (%.0f %%)",
                            d.getName(), donnees.get(cle), donnees.get(cle) * 100.0 / somme));
                }
                i++;
            }
        });

        // Phrase de conclusion
        String cleTop = cles.stream().max((a, b) -> Integer.compare(donnees.get(a), donnees.get(b))).get();
        int termines = donnees.getOrDefault("CLOTURE", 0);
        int enAttente = donnees.getOrDefault("EN_ATTENTE", 0);
        lblInsightStatut.setText(String.format(
                "Statut le plus fréquent : %s (%d sur %d). %d ticket(s) en attente. "
                        + "Taux de traitement : %.0f %% des tickets sont terminés.",
                LIBELLES_STATUT.getOrDefault(cleTop, cleTop), donnees.get(cleTop), somme,
                enAttente, termines * 100.0 / somme));
    }

    // ================================================================= BARRES

    /** Services triés du plus au moins demandé, un nom coupé sur deux lignes si long. */
    private List<Barre> barresServices(Map<String, Integer> donnees) {
        List<Map.Entry<String, Integer>> lignes = new ArrayList<>(donnees.entrySet());
        lignes.sort(Map.Entry.<String, Integer>comparingByValue().reversed());

        List<Barre> barres = new ArrayList<>();
        int i = 0;
        for (Map.Entry<String, Integer> l : lignes) {
            barres.add(new Barre(couper(l.getKey(), 14), l.getKey(), l.getValue(),
                    PALETTE[i % PALETTE.length]));
            i++;
        }
        return barres;
    }

    /** Jours dans l'ordre chronologique ; le jour le plus chargé est en orange. */
    private List<Barre> barresJours(Map<String, Integer> donnees) {
        int max = donnees.values().stream().mapToInt(Integer::intValue).max().orElse(0);
        boolean maxDejaPris = false;
        List<Barre> barres = new ArrayList<>();
        for (Map.Entry<String, Integer> l : donnees.entrySet()) {
            String court = l.getKey();
            String long_ = l.getKey();
            try {
                LocalDate d = LocalDate.parse(l.getKey());
                court = JOUR_COURT.format(d);
                long_ = JOUR_LONG.format(d);
            } catch (RuntimeException ignore) { /* date illisible : on garde le texte brut */ }

            boolean estMax = l.getValue() == max && max > 0 && !maxDejaPris;
            if (estMax) maxDejaPris = true;
            barres.add(new Barre(court, long_, l.getValue(),
                    estMax ? COULEUR_JOUR_MAX : COULEUR_JOUR));
        }
        return barres;
    }

    private void configurerBarres(BarChart<String, Number> g, String axeX, String axeY) {
        g.setTitle(null);                    // le titre est un Label dans le FXML
        g.setAnimated(false);
        g.setLegendVisible(false);
        g.setCategoryGap(25);
        g.getXAxis().setLabel(axeX);
        g.getYAxis().setLabel(axeY);
        g.getXAxis().setTickLabelFill(Color.web(TEXTE));
        g.getYAxis().setTickLabelFill(Color.web(TEXTE));
        ((NumberAxis) g.getYAxis()).setMinorTickVisible(false);
    }

    private void remplirBarres(BarChart<String, Number> graphique, List<Barre> barres,
                               int total, Label lblInsight, String intitule, String unite) {
        graphique.getData().clear();

        if (barres.isEmpty() || barres.stream().mapToInt(Barre::valeur).sum() == 0) {
            lblInsight.setText("Aucune donnée pour le moment.");
            return;
        }

        // Axe Y : uniquement des entiers, avec de la place au-dessus de la plus grande barre
        int max = barres.stream().mapToInt(Barre::valeur).max().orElse(0);
        int haut = max + Math.max(1, (int) Math.ceil(max * 0.2));
        NumberAxis y = (NumberAxis) graphique.getYAxis();
        y.setAutoRanging(false);
        y.setLowerBound(0);
        y.setUpperBound(haut);
        y.setTickUnit(Math.max(1, Math.ceil(haut / 6.0)));

        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        for (Barre b : barres) {
            XYChart.Data<String, Number> data = new XYChart.Data<>(b.etiquette(), b.valeur());
            data.nodeProperty().addListener((obs, ancien, noeud) -> {
                if (noeud != null) {
                    noeud.setStyle("-fx-bar-fill: " + b.couleur() + ";");
                    infobulle(noeud, b.infobulle() + " : " + b.valeur() + " ticket(s)");
                    afficherValeur(b.valeur(), noeud);
                }
            });
            serie.getData().add(data);
        }
        graphique.getData().add(serie);

        // Phrase de conclusion
        Barre top = barres.stream().max((a, b) -> Integer.compare(a.valeur(), b.valeur())).get();
        double moyenne = barres.stream().mapToInt(Barre::valeur).average().orElse(0);
        double pct = total == 0 ? 0 : top.valeur() * 100.0 / total;
        lblInsight.setText(String.format(
                "%s : %s (%d ticket(s), soit %.0f %% du total). Moyenne : %.1f ticket(s) par %s.",
                intitule, top.infobulle(), top.valeur(), pct, moyenne, unite));
    }

    /** Écrit le nombre exact de tickets au-dessus de chaque barre. */
    private void afficherValeur(int valeur, Node barre) {
        Text t = new Text(String.valueOf(valeur));
        t.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-fill: " + TEXTE + ";");
        t.setMouseTransparent(true);

        Runnable ajouter = () -> {
            if (barre.getParent() instanceof Group g && !g.getChildren().contains(t)) {
                g.getChildren().add(t);
            }
        };
        barre.parentProperty().addListener((obs, ancien, parent) -> {
            if (ancien instanceof Group g) g.getChildren().remove(t);   // actualisation
            ajouter.run();
        });
        ajouter.run();

        barre.boundsInParentProperty().addListener((obs, a, b) -> {
            t.setLayoutX(Math.round(b.getMinX() + b.getWidth() / 2 - t.prefWidth(-1) / 2));
            t.setLayoutY(Math.round(b.getMinY() - 6));
        });
    }

    // ================================================================ OUTILS

    private void infobulle(Node noeud, String texte) {
        Tooltip tip = new Tooltip(texte);
        tip.setShowDelay(Duration.millis(100));
        tip.setStyle("-fx-font-size: 13px;");
        Tooltip.install(noeud, tip);
    }

    /** Coupe un nom long sur plusieurs lignes pour qu'il tienne sous la barre. */
    private static String couper(String nom, int largeurMax) {
        StringBuilder res = new StringBuilder();
        int ligne = 0;
        for (String mot : nom.split(" ")) {
            if (ligne > 0 && ligne + 1 + mot.length() > largeurMax) {
                res.append('\n');
                ligne = 0;
            } else if (ligne > 0) {
                res.append(' ');
                ligne++;
            }
            res.append(mot);
            ligne += mot.length();
        }
        return res.toString();
    }

    // ============================================================= NAVIGATION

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
