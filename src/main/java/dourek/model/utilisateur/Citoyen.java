package dourek.model.utilisateur;

import java.util.List;
import java.util.ArrayList;

public class Citoyen extends Utilisateur {

    private int age;
    private boolean estHandicape;
    //private List<Ticket> ticketsActifs;

    public Citoyen(int id, String nom, String email,
                   String motDePasse, int age,
                   boolean estHandicape) {

        super(id, nom, email, motDePasse);
        this.age = age;
        this.estHandicape = estHandicape;
        //this.ticketsActifs = new ArrayList<>();
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public boolean isHandicape() {
        return estHandicape;
    }

    public void setEstHandicape(boolean estHandicape) {
        this.estHandicape = estHandicape;
    }

   /*public List<Ticket> getTicketsActifs() {
    return ticketsActifs;
    }

    public void setTicketsActifs(List<Ticket> ticketsActifs) {
        this.ticketsActifs = ticketsActifs;
    }

    public Ticket prendreTicket(Service s) {

        // À compléter après vérification du constructeur de Ticket
        return null;
    }
    public void annulerTicket(Ticket t) {
        ticketsActifs.remove(t);
    }*/


}


