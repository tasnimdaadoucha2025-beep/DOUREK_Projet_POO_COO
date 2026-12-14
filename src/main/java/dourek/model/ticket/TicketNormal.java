package dourek.model.ticket;

import dourek.model.service.Service;
import dourek.model.utilisateur.Citoyen;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class TicketNormal extends Ticket {

    public TicketNormal(String numero, Citoyen citoyen, Service service, LocalDate dateArrivee,
                        LocalTime heureArrivee) {
        super(numero, citoyen, service, LocalDateTime.now(), dateArrivee, heureArrivee, "EN_ATTENTE");
    }
    //constructeur2:reco,struire un ticket déjà enregistré(aller d'un statut a un autre)
    public TicketNormal(String numero, Citoyen citoyen, Service service,
                        LocalDateTime dateCreation, LocalDate dateArrivee,
                        LocalTime heureArrivee, String statut) {
        super(numero, citoyen, service, dateCreation, dateArrivee, heureArrivee, statut);
    }


    @Override
    public double calculerPriorite() {
        return Duration.between(dateCreation, LocalDateTime.now()).toMinutes();
    }
}
