package dourek.model.ticket;

import dourek.model.service.Service;
import dourek.model.utilisateur.Citoyen;

import java.time.LocalDateTime;


public abstract class Ticket {
    protected String numero;
    protected Citoyen citoyen;
    protected Service service;
    protected LocalDateTime heureArrivee;
    protected StatutTicket statut;

    public Ticket(String numero, Citoyen citoyen, Service service ,LocalDateTime heureArrivee, String statut) {
        this.numero = numero;
        this.citoyen = citoyen;
        this.service = service;
        this.heureArrivee = heureArrivee;
        this.statut = StatutTicket.valueOf(statut);//valueOf transforme un texte en valeur de l'enum
    }
    //getters
    public String getNumero() {
        return numero;
    }

    public Citoyen getCitoyen() {
        return citoyen;
    }

    public Service getService() {
        return service;
    }

    public LocalDateTime getHeureArrivee() {
        return heureArrivee;
    }

    public StatutTicket getStatut() {
        return statut;
    }
    // Seuls les passages logiques sont autorisés
    public void changerStatut(StatutTicket nouveau) {
        boolean autorise=(statut==StatutTicket.EN_ATTENTE &&(nouveau == StatutTicket.APPELE || nouveau == StatutTicket.ANNULE))
                || (statut == StatutTicket.APPELE && (nouveau == StatutTicket.EN_COURS || nouveau == StatutTicket.ABSENT))
                || (statut == StatutTicket.EN_COURS && nouveau == StatutTicket.CLOTURE);
        if (!autorise) {
            throw new IllegalStateException("Changement interdit : " + statut + " vers " + nouveau);
        }
        statut=nouveau;
    }
    public void annuler() {
        changerStatut(StatutTicket.ANNULE);
    }

    public abstract double calculerPriorite();




}
