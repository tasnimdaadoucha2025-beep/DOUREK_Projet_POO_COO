package dourek.controller;


import dourek.model.statistique.Statistiques;

import java.util.Map;

public class StatistiquesController {

    // Le modele l objet qui contient les chiffres
    private Statistiques statistiques;

    // Le controleur reçcit le modèle quand on le cree
    public StatistiquesController(Statistiques statistiques) {
        this.statistiques = statistiques;
    }

    // Demande les chiffres au modele et les donne a la vue
    public Map<String, Double> getIndicateurs() {
        return statistiques.genererIndicateurs();
    }
}