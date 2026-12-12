package Service;

import Model.Ticket;
import dourek.Statistiqueable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FileAttente implements Statistiqueable {
    private final List<Ticket> tickets;
    private int totalTicketsTraites;

    public FileAttente() {
        this.tickets = new ArrayList<>();
        this.totalTicketsTraites = 0;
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
        totalTicketsTraites++;
        return tickets.remove(0);
    }

    public Ticket consulterSuivant() {
        if (tickets.isEmpty()) {
            return null;
        }
        trierParPriorite();
        return tickets.get(0);
    }

    public boolean retirerTicket(Ticket t) {
        return tickets.remove(t);
    }

    public void trierParPriorite() {
        tickets.sort(
                Comparator.comparingDouble(Ticket::calculerPriorite).reversed()
                        .thenComparing(Ticket::getHeureArrivee, Comparator.nullsLast(Comparator.naturalOrder()))
        );
    }

    public int taille() {
        return tickets.size();
    }

    public boolean estVide() {
        return tickets.isEmpty();
    }

    public int getTotalTicketsTraites() {
        return totalTicketsTraites;
    }

    public List<Ticket> getTickets() {
        return Collections.unmodifiableList(tickets);
    }

    @Override
    public Map<String, Double> genererIndicateurs() {
        return new HashMap<>();
    }
}
