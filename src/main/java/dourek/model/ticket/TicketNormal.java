package dourek.model.ticket;

import dourek.model.service.Service;
import dourek.model.utilisateur.Citoyen;

import java.time.Duration;
import java.time.LocalDateTime;

public class TicketNormal extends Ticket {

    public TicketNormal(String numero, Citoyen citoyen, Service service) {
        super(numero, citoyen, service, LocalDateTime.now(), "EN_ATTENTE");
    }

    @Override
    public double calculerPriorite() {
        long minutesAttente=Duration.between(heureArrivee, LocalDateTime.now()).toMinutes();
        return minutesAttente;
    }
}
