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

    @Override
    public double calculerPriorite() {
        return Duration.between(dateCreation, LocalDateTime.now()).toMinutes();
    }
}
