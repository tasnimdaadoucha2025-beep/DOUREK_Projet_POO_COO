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
    private static final int DUREE_MOYENNE_PAR_DEFAUT = 5;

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

    public int getPosition(Ticket t) {
        if (t == null) {
            return -1;
        }
        trierParPriorite();
        int index = tickets.indexOf(t);
        return index == -1 ? -1 : index + 1;
    }

    public int estimerAttente(Ticket t) {
        return estimerAttente(t, DUREE_MOYENNE_PAR_DEFAUT, 1);
    }

    public int estimerAttente(Ticket t, int dureeMoyenneMinutes, int nbGuichetsOuverts) {
        int position = getPosition(t);
        if (position <= 0) {
            return -1;
        }
        int personnesDevant = position - 1;
        int duree = Math.max(1, dureeMoyenneMinutes);
        int guichets = Math.max(1, nbGuichetsOuverts);
        return (int) Math.ceil((double) (personnesDevant * duree) / guichets);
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
        Map<String, Double> indicateurs = new HashMap<>();
        indicateurs.put("tailleFile", (double) tickets.size());
        indicateurs.put("ticketsTraites", (double) totalTicketsTraites);

        double prioriteMax = tickets.stream()
                .mapToDouble(Ticket::calculerPriorite)
                .max()
                .orElse(0.0);
        indicateurs.put("prioriteMax", prioriteMax);

        double attenteMoyenne = tickets.isEmpty() ? 0.0 :
                tickets.stream()
                        .mapToInt(this::estimerAttente)
                        .average()
                        .orElse(0.0);
        indicateurs.put("tempsAttenteEstimeMoyen", attenteMoyenne);

        return indicateurs;
    }
}
