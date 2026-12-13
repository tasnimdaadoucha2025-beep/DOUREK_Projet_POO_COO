package dourek.model.service;

import dourek.model.statistique.*;
import dourek.model.ticket.Ticket;

import java.util.LinkedHashMap;
import java.util.Map;

public class Guichet implements Statistiquable {

    private final int numero;
    private boolean ouvert;
    private Agent agent;
    private Ticket ticketEnCours;
    private int ticketsTraites;

    public Guichet(int numero) {
        if (numero <= 0) throw new IllegalArgumentException("Le numéro de guichet doit être > 0.");
        this.numero = numero;
        this.ouvert = false;
    }

    public void ouvrir() { ouvert = true; }

    public void fermer() {
        if (ticketEnCours != null)
            throw new IllegalStateException("Impossible de fermer : un ticket est en cours de traitement.");
        ouvert = false;
    }

    public void traiter(Ticket t) {
        if (!ouvert) throw new IllegalStateException("Le guichet n°" + numero + " est fermé.");
        if (ticketEnCours != null) throw new IllegalStateException("Le guichet n°" + numero + " est déjà occupé.");
        if (t == null) throw new IllegalArgumentException("Ticket null.");
        ticketEnCours = t;
        t.changerStatut(StatutTicket.EN_COURS);
    }

    public void terminerTraitement() {
        if (ticketEnCours != null) {
            ticketEnCours.changerStatut(StatutTicket.CLOTURE);
            ticketEnCours = null;
            ticketsTraites++;
        }
    }

    public boolean estOccupe() { return ticketEnCours != null; }

    @Override
    public Map<String, Double> genererIndicateurs() {
        Map<String, Double> m = new LinkedHashMap<>();
        m.put("numero", (double) numero);
        m.put("ouvert", ouvert ? 1.0 : 0.0);
        m.put("occupe", estOccupe() ? 1.0 : 0.0);
        m.put("ticketsTraites", (double) ticketsTraites);
        return m;
    }

    public int getNumero() { return numero; }
    public boolean isOuvert() { return ouvert; }
    public Agent getAgent() { return agent; }
    public void setAgent(Agent agent) { this.agent = agent; }
    public Ticket getTicketEnCours() { return ticketEnCours; }
}
