package Models;

import java.security.Provider;
import java.time.LocalDateTime;

public class Ticket {
    private String numero;
    private Citoyen citoyen;
    private Service service;
    private LocalDateTime heureArrivee;
    private String statut;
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

    public String getStatut() {
        return statut;
    }
    //setter
    public void changerStatut(String nouveauStatut) {
        /** on Change le statut seulement si le passage est logique (EN_ATTENTE -> APPELE -> EN_COURS -> CLOTURE,
         ou EN_ATTENTE -> ANNULE, APPELE -> ABSENT) ; sinon une IllegalStateException est lancée, pour qu'un ticket ne soit jamais traité deux fois.
         */
        boolean autorise=false;
        if (statut.equals("EN_ATTENTE") && (nouveauStatut.equals("APPELE") || nouveauStatut.equals("ANNULE"))){
            autorise=true;}
        if (statut.equals("APPELE") && (nouveauStatut.equals("EN_COURS") || nouveauStatut.equals("ABSENT"))){
            autorise=true;}
        if (statut.equals("EN_COURS") && nouveauStatut.equals("CLOTURE")){
            autorise = true;}
        if (!autorise) {
            throw new IllegalStateException("Changement interdit : " + statut + " vers " + nouveauStatut);}
        this.statut = nouveauStatut;
    }

    public Ticket(String numero, Citoyen citoyen, Service service, LocalDateTime heureArrivee, String statut) {
        this.numero = numero;
        this.citoyen = citoyen;
        this.service = service;
        this.heureArrivee = heureArrivee;
        this.statut = statut;
    }
}
