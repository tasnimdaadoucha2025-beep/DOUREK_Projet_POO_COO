package dourek.view;
import dourek.model.statistique.Statistiques;
import dourek.controller.StatistiquesController;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.Map;

public class StatistiquesView extends Application {

    @Override
    public void start(Stage fenetre) {

        // Données de démonstration (factices)
        Statistiques stats = new Statistiques();
        stats.enregistrerTicketTraite(10, 9);
        stats.enregistrerTicketTraite(20, 9);
        stats.enregistrerTicketTraite(30, 10);

        // Le contrôleur reçoit le modèle
        StatistiquesController controleur = new StatistiquesController(stats);

        // Une boîte qui range les éléments les uns sous les autres
        VBox boite = new VBox(10);
        boite.setPadding(new Insets(20));

        // Le titre
        Label titre = new Label("Tableau de bord statistique");
        boite.getChildren().add(titre);

        // Une ligne de texte pour chaque chiffre
        Map<String, Double> chiffres = controleur.getIndicateurs();
        for (String nom : chiffres.keySet()) {
            Label ligne = new Label(nom + " : " + chiffres.get(nom));
            boite.getChildren().add(ligne);
        }

        // On affiche la fenêtre
        fenetre.setScene(new Scene(boite, 350, 200));
        fenetre.setTitle("DOUREK - Statistiques");
        fenetre.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}