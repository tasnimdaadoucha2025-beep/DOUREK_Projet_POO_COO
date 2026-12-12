package dourek.controller;

import dourek.model.rendezvous.CreneauRendezVous;
import dourek.model.utilisateur.Citoyen;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class RendezVousController {

    // La liste de tous les creneaux
    private List<CreneauRendezVous> creneaux = new ArrayList<>();

    // Donne la liste des creneaux à la vue
    public List<CreneauRendezVous> getCreneaux() {
        return creneaux;
    }

    // Cree un nouveau creneau avec la capacite choisie par ldministrateur
    public void ajouterCreneau(LocalDate date, LocalTime heure, int capacite) {
        CreneauRendezVous creneau = new CreneauRendezVous();
        creneaux.add(creneau);
    }

    // Reserve une place pour un citoyen et renvoie un message pour l ecran
    public String reserver(CreneauRendezVous creneau, Citoyen citoyen) {

        // si aucun creneau nest choisi
        if (creneau == null) {
            return "Veuillez choisir un créneau.";
        }

        // si le citoyen a deja reservece creneau
        if (creneau.getReservations().contains(citoyen)) {
            return "Vous avez déjà réservé ce créneau.";
        }

        // si le creneau est complet
        if (creneau.estComplet()) {
            return "Ce créneau est complet.";
        }

        // sinon, on reserve
        creneau.reserver(citoyen);
        return "Réservation confirmée.";
    }

    // Annule la reservation d'un citoyen et renvoie un message pour l'ecran
    public String annuler(CreneauRendezVous creneau, Citoyen citoyen) {

        // si aucun creneau n'est choisi
        if (creneau == null) {
            return "Veuillez choisir un créneau.";
        }

        // si le citoyen n'avait pas reserve ce creneau
        if (!creneau.getReservations().contains(citoyen)) {
            return "Vous n'avez pas réservé ce créneau.";
        }

        // sinon, on annule
        creneau.annuler(citoyen);
        return "Réservation annulée.";
    }
}