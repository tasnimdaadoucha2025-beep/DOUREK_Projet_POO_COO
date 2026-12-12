package Service;

import Model.Ticket;
import dourek.Statistiqueable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FileAttente implements Statistiqueable {
    private final List<Ticket> tickets;

    public FileAttente() {
        this.tickets = new ArrayList<>();
    }

    public void ajouter(Ticket t) {
        if (t != null && !tickets.contains(t)) {
            tickets.add(t);
            trierParPriorite();
        }
    }

    public Ticket retirerSuivant() {
        if (tickets.isEmpty()) {
            return null;
        }
        trierParPriorite();
        return tickets.remove(0);
    }

    public int taille() {
        return tickets.size();
    }

    public boolean estVide() {
        return tickets.isEmpty();
    }

    public List<Ticket> getTickets() {
        return Collections.unmodifiableList(tickets);
    }

    public void trierParPriorite() {
        // Sera implémenté à l'étape suivante
    }

    @Override
    public Map<String, Double> genererIndicateurs() {
        return new HashMap<>();
    }
}
