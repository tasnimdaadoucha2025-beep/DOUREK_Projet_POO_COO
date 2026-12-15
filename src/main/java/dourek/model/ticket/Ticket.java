package dourek.model.ticket;

import dourek.model.service.Service;
import dourek.model.utilisateur.Citoyen;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public abstract class Ticket implements  Annulable,Priorisable {
    protected String numero;
    protected Citoyen citoyen;
    protected Service service;
    protected LocalDateTime dateCreation;
    protected LocalDate dateArrivee;
    protected LocalTime heureArrivee;
    protected StatutTicket statut;

    public Ticket(String numero, Citoyen citoyen, Service service,
                  LocalDateTime dateCreation, LocalDate dateArrivee, LocalTime heureArrivee, String statut) {
        this.numero = numero;
        this.citoyen = citoyen;
        this.service = service;
        this.dateCreation = dateCreation;
        this.dateArrivee = dateArrivee;
        this.heureArrivee = heureArrivee;
        this.statut = StatutTicket.valueOf(statut);
    }

    // getters
    public String getNumero() { return numero; }
    public Citoyen getCitoyen() { return citoyen; }
    public Service getService() { return service; }
    public LocalDateTime getDateCreation() { return dateCreation; }
    public LocalDate getDateArrivee() { return dateArrivee; }
    public LocalTime getHeureArrivee() { return heureArrivee; }
    public StatutTicket getStatut() { return statut; }

    @Override
    public abstract double calculerPriorite();

    // Seuls les passages logiques sont autorisés
    public void changerStatut(StatutTicket nouveau) {
        boolean autorise = (statut == StatutTicket.EN_ATTENTE
                && (nouveau == StatutTicket.APPELE || nouveau == StatutTicket.ANNULE))
                || (statut == StatutTicket.APPELE
                && (nouveau == StatutTicket.EN_COURS || nouveau == StatutTicket.ABSENT))
                || (statut == StatutTicket.EN_COURS && nouveau == StatutTicket.CLOTURE);
        if (!autorise) {
            throw new IllegalStateException("Changement interdit : " + statut + " vers " + nouveau);
        }
        statut = nouveau;
    }
    @Override
    public void annuler() {
        changerStatut(StatutTicket.ANNULE);
    }
}