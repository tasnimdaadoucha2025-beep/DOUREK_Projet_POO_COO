package dourek;

import Model.Ticket;
import Service.FileAttente;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;
import java.util.Map;

public class AgentApp extends Application {

    private final FileAttente fileAttente = new FileAttente();
    private final ObservableList<Ticket> ticketsObservable = FXCollections.observableArrayList();
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

    private int compteurTickets = 1;
    private Label lblTicketEnCours;
    private Label lblStats;
    private TableView<Ticket> tableTickets;

    @Override
    public void start(Stage primaryStage) {
        // Initialisation avec quelques tickets de démonstration
        fileAttente.ajouter(creerTicketDemo("N-" + String.format("%03d", compteurTickets++), 1.0));
        fileAttente.ajouter(creerTicketDemo("P-" + String.format("%03d", compteurTickets++), 3.0));
        fileAttente.ajouter(creerTicketDemo("N-" + String.format("%03d", compteurTickets++), 1.0));

        // En-tête
        Label titre = new Label("DOUREK — Espace Agent de Guichet");
        titre.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1b4332;");

        lblTicketEnCours = new Label("Aucun ticket appelé pour le moment");
        lblTicketEnCours.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #2d6a4f; -fx-background-color: #d8f3dc; -fx-padding: 10 15; -fx-background-radius: 6;");

        VBox header = new VBox(10, titre, lblTicketEnCours);
        header.setPadding(new Insets(15));
        header.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #dee2e6; -fx-border-width: 0 0 1 0;");

        // Tableau de la file d'attente
        tableTickets = new TableView<>(ticketsObservable);
        tableTickets.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<Ticket, String> colPos = new TableColumn<>("Position");
        colPos.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(fileAttente.getPosition(data.getValue()))));

        TableColumn<Ticket, String> colNum = new TableColumn<>("Numéro");
        colNum.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNumero()));

        TableColumn<Ticket, String> colPrio = new TableColumn<>("Priorité");
        colPrio.setCellValueFactory(data -> new SimpleStringProperty(String.format("%.1f", data.getValue().calculerPriorite())));

        TableColumn<Ticket, String> colHeure = new TableColumn<>("Arrivée");
        colHeure.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getHeureArrivee() != null ? data.getValue().getHeureArrivee().format(timeFormatter) : "-"
        ));

        TableColumn<Ticket, String> colAttente = new TableColumn<>("Attente estimée");
        colAttente.setCellValueFactory(data -> new SimpleStringProperty(fileAttente.estimerAttente(data.getValue()) + " min"));

        tableTickets.getColumns().addAll(colPos, colNum, colPrio, colHeure, colAttente);

        // Barre d'actions Agent
        Button btnAppeler = new Button("Appeler le suivant");
        btnAppeler.setStyle("-fx-background-color: #2d6a4f; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 16;");
        btnAppeler.setOnAction(e -> appelerSuivant());

        Button btnAjouterNormal = new Button("+ Ticket Normal");
        btnAjouterNormal.setOnAction(e -> {
            fileAttente.ajouter(creerTicketDemo("N-" + String.format("%03d", compteurTickets++), 1.0));
            rafraichirVue();
        });

        Button btnAjouterPrio = new Button("+ Ticket Prioritaire");
        btnAjouterPrio.setStyle("-fx-background-color: #e9c46a; -fx-font-weight: bold;");
        btnAjouterPrio.setOnAction(e -> {
            fileAttente.ajouter(creerTicketDemo("P-" + String.format("%03d", compteurTickets++), 3.0));
            rafraichirVue();
        });

        Button btnRetirer = new Button("Annuler sélection");
        btnRetirer.setStyle("-fx-background-color: #e76f51; -fx-text-fill: white;");
        btnRetirer.setOnAction(e -> retirerSelection());

        HBox barreActions = new HBox(10, btnAppeler, btnAjouterNormal, btnAjouterPrio, btnRetirer);
        barreActions.setAlignment(Pos.CENTER_LEFT);
        barreActions.setPadding(new Insets(12, 15, 5, 15));

        // Pied de page : Statistiques temps réel (Statistiqueable)
        lblStats = new Label();
        lblStats.setStyle("-fx-font-size: 13px; -fx-text-fill: #343a40; -fx-padding: 10 15;");

        VBox bottomBox = new VBox(5, barreActions, lblStats);
        bottomBox.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #dee2e6; -fx-border-width: 1 0 0 0;");

        BorderPane root = new BorderPane();
        root.setTop(header);
        root.setCenter(tableTickets);
        root.setBottom(bottomBox);

        rafraichirVue();

        Scene scene = new Scene(root, 760, 480);
        primaryStage.setTitle("DOUREK - Interface Agent");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void appelerSuivant() {
        Ticket suivant = fileAttente.retirerSuivant();
        if (suivant != null) {
            lblTicketEnCours.setText("Ticket en cours de traitement : " + suivant.getNumero()
                    + " (Priorité : " + suivant.calculerPriorite() + ")");
        } else {
            lblTicketEnCours.setText("La file d'attente est vide.");
        }
        rafraichirVue();
    }

    private void retirerSelection() {
        Ticket selection = tableTickets.getSelectionModel().getSelectedItem();
        if (selection != null) {
            fileAttente.retirerTicket(selection);
            rafraichirVue();
        }
    }

    private void rafraichirVue() {
        fileAttente.trierParPriorite();
        ticketsObservable.setAll(fileAttente.getTickets());
        tableTickets.refresh();

        Map<String, Double> stats = fileAttente.genererIndicateurs();
        lblStats.setText(String.format(
                "En attente : %.0f   |   Traités : %.0f   |   Priorité max : %.1f   |   Attente moyenne estimée : %.1f min",
                stats.getOrDefault("tailleFile", 0.0),
                stats.getOrDefault("ticketsTraites", 0.0),
                stats.getOrDefault("prioriteMax", 0.0),
                stats.getOrDefault("tempsAttenteEstimeMoyen", 0.0)
        ));
    }

    private Ticket creerTicketDemo(String numero, double priorite) {
        return new Ticket(numero) {
            @Override
            public double calculerPriorite() {
                return priorite;
            }
        };
    }

    public static void main(String[] args) {
        launch(args);
    }
}
