package dourek.model.statistique;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Statistiques implements Statistiqueable {

    // Liste des temps d'attente de chaque ticket traité
    private List<Integer> attentes = new ArrayList<>();

    // Dictionnaire : heure -> nombre de tickets traités à cette heure
    private Map<Integer, Integer> affluenceParHeure = new HashMap<>();

    // Enregistre un ticket traité (son attente et son heure)
    public void enregistrerTicketTraite(int attente, int heure) {

        // on ajoute le temps d'attente à la liste
        attentes.add(attente);

        // on part de 0 ticket pour cette heure
        int ancien = 0;

        // si cette heure est déjà dans le dictionnaire
        if (affluenceParHeure.containsKey(heure)) {
            //  on lit son nombre de tickets actuel
            ancien = affluenceParHeure.get(heure);
        }

        // on enregistre le nombre de tickets de cette heure, plus 1
        affluenceParHeure.put(heure, ancien + 1);
    }

    // Donne le nombre de tickets traités
    public int nombreTicketsTraites() {

        // nombre de tickets = nombre d'attentes dans la liste
        return attentes.size();
    }

    // Calcule le temps d'attente moyen
    public double calculerAttenteMoyenne() {

        // s'il n'y a aucun ticket, la moyenne est 0
        if (attentes.size() == 0) {
            return 0;
        }

        // le total commence à 0
        double somme = 0;

        // pour chaque temps d'attente
        for (int a : attentes) {
            //on l'ajoute au total
            somme = somme + a;
        }

        // moyenne = total divisé par le nombre de tickets
        return somme / attentes.size();
    }

    // Rassemble les chiffres dans un dictionnaire pour l'écran
    @Override // on redefinit la methode genererIndicateurs()
    public Map<String, Double> genererIndicateurs() {

        // on crée un dictionnaire vide
        Map<String, Double> indicateurs = new LinkedHashMap<>();

        // on ajoute le nombre de tickets traités
        indicateurs.put("Tickets traités", (double) nombreTicketsTraites());

        // on ajoute le temps d'attente moyen
        indicateurs.put("Temps d'attente moyen (min)", calculerAttenteMoyenne());

        // on renvoie le dictionnaire rempli
        return indicateurs;
    }
}