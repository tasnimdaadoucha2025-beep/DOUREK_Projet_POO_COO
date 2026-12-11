package Service;
import java.util.*;
import Model.Ticket;
public class FileAttente {
    private final List<Ticket> tickets = new ArrayList<>();
    public void ajouter(Ticket t) { tickets.add(t); }
    public Ticket retirerSuivant() { return tickets.isEmpty() ? null : tickets.remove(0); }
    public int taille() { return tickets.size(); }
}
