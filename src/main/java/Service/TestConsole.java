package Service;

import Model.*;
public class TestConsoleMembre2 {
    static int ok = 0, ko = 0;
    static void check(String nom, boolean cond) { System.out.println((cond ? "[OK] " : "[KO] ") + nom); if (cond) ok++; else ko++; }

    public static void main(String[] args) {
        Service s = new ServiceAdministratif("État civil", 10, "Acte de naissance");
        Guichet g1 = new Guichet(1), g2 = new Guichet(2);
        s.ajouterGuichet(g1); s.ajouterGuichet(g2);
        Citoyen c = new Citoyen("Ali");

        check("indisponible tant qu'aucun guichet n'est ouvert", !s.verifierDisponibilite(c));
        g1.ouvrir();
        check("disponible avec un guichet ouvert", s.verifierDisponibilite(c));
        check("durée estimée file vide = durée moyenne", s.estimerDureeTraitement() == 10);

        for (int i = 0; i < 4; i++) s.getFile().ajouter(new TicketNormal("T" + i, null, s));
        check("4 en attente, 1 guichet ouvert -> 50 min", s.estimerDureeTraitement() == 50);
        g2.ouvrir();
        check("4 en attente, 2 guichets ouverts -> 30 min", s.estimerDureeTraitement() == 30);

        Ticket t = new TicketNormal("T9", c, s);
        c.getTicketsActifs().add(t);
        check("refuse un 2e ticket actif pour le même service", !s.verifierDisponibilite(c));

        g1.traiter(t);
        check("ticket EN_COURS sur le guichet", g1.estOccupe() && t.getStatut() == StatutTicket.EN_COURS);
        try { g1.fermer(); check("fermeture refusée si occupé", false); }
        catch (IllegalStateException e) { check("fermeture refusée si occupé", true); }
        g1.terminerTraitement();
        g1.fermer();
        check("guichet fermé après libération", !g1.isOuvert() && t.getStatut() == StatutTicket.CLOTURE);
        try { g1.traiter(t); check("traiter refusé sur guichet fermé", false); }
        catch (IllegalStateException e) { check("traiter refusé sur guichet fermé", true); }
        try { s.ajouterGuichet(new Guichet(1)); check("numéro de guichet en double refusé", false); }
        catch (IllegalArgumentException e) { check("numéro de guichet en double refusé", true); }
        try { new ServiceAdministratif("", 5, "x"); check("nom vide refusé", false); }
        catch (IllegalArgumentException e) { check("nom vide refusé", true); }
        System.out.println(s.genererIndicateurs());
        System.out.println("Résultat : " + ok + " OK, " + ko + " KO");
    }
}

