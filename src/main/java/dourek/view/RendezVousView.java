package dourek.view;

import dourek.controller.RendezVousController;
import dourek.model.rendezvous.CreneauRendezVous;
import dourek.model.utilisateur.Citoyen;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.LocalTime;

public class RendezVousView extends Application {

    @Override
    public void start(Stage fenetre) {

        // Le contrôleur, avec deux créneaux de démonstration
        RendezVousController controleur = new RendezVousController();
        controleur.ajouterCreneau(LocalDate.of(2027, 1, 15), LocalTime.of(10, 0), 3);
        controleur.ajouterCreneau(LocalDate.of(2027, 1, 15), LocalTime.of(11, 0), 1);

        // Un citoyen de démonstration (À ADAPTER selon le constructeur de Citoyen)
        Citoyen citoyen = new Citoyen();

        // Le titre
        Label titre = new Label("Réservation de rendez-vous");

        // La liste des créneaux
        ListView<CreneauRendezVous> liste = new ListView<>();
        liste.getItems().addAll(controleur.getCreneaux());

        // Comment afficher chaque créneau dans la liste
        liste.setCellFactory(l -> new ListCell<CreneauRendezVous>() {
            @Override
            protected void updateItem(CreneauRendezVous c, boolean vide) {
                super.updateItem(c, vide);
                if (vide || c == null) {
                    setText(null);
                } else {
                    setText(c.getDate() + " à " + c.getHeure() + "  ("
                            + c.getReservations().size() + "/" + c.getCapacite() + " places)");
                }
            }
        });

        // Le message affiché sous les boutons
        Label message = new Label("");

        // Les boutons
        Button boutonReserver = new Button("Réserver");
        Button boutonAnnuler = new Button("Annuler");

        // Clic sur Réserver
        boutonReserver.setOnAction(e -> {
            CreneauRendezVous choisi = liste.getSelectionModel().getSelectedItem();
            message.setText(controleur.reserver(choisi, citoyen));
            liste.refresh();
        });

        // Clic sur Annuler
        boutonAnnuler.setOnAction(e -> {
            CreneauRendezVous choisi = liste.getSelectionModel().getSelectedItem();
            message.setText(controleur.annuler(choisi, citoyen));
            liste.refresh();
        });

        // Les boutons côte à côte, puis tout rangé verticalement
        HBox boutons = new HBox(10, boutonReserver, boutonAnnuler);
        VBox boite = new VBox(10, titre, liste, boutons, message);
        boite.setPadding(new Insets(20));

        fenetre.setScene(new Scene(boite, 400, 300));
        fenetre.setTitle("DOUREK - Rendez-vous");
        fenetre.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}