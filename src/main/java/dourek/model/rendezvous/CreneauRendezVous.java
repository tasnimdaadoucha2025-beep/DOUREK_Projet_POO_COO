package dourek.model.rendezvous;

import dourek.model.utilisateur.Citoyen;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class CreneauRendezVous {
    private LocalDate date;
    private LocalTime heure;
    private int capacite;
    private List<Citoyen> reservations;

    public boolean estComplet() {
        return reservations.size() >= capacite;
    }
    public boolean reserver(Citoyen c) {
        if (estComplet() || reservations.contains(c)) {
            return false;
        }
        reservations.add(c);
        return true;
    }
    public void annuler(Citoyen c) {
        reservations.remove(c);
    }
    public LocalDate getDate() {
        return date;
    }

    public LocalTime getHeure() {
        return heure;
    }

    public int getCapacite() {
        return capacite;
    }

    public List<Citoyen> getReservations() {
        return reservations;
    }
    public int getPlacesRestantes() {
        return capacite - reservations.size();
    }

}
