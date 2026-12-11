package Models;

import java.security.Provider;
import java.time.LocalDateTime;

public class Ticket {
    private String numero;
    private Citoyen citoyen;
    private Service service;
    private LocalDateTime heureArrivee;
    private String statut;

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

}
