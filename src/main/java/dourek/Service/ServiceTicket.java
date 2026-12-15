package dourek.Service;

import dourek.database.DatabaseConnection;
import dourek.model.service.Service;
import dourek.model.ticket.*;
import dourek.model.utilisateur.Citoyen;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import java.util.ArrayList;
import java.util.List;

public class ServiceTicket {

    public Ticket reserverTicket(Citoyen citoyen, Service service, LocalDate dateArrivee,
                                 LocalTime heureArrivee) {

        // Vérifications
        if (citoyen==null) {
            throw new IllegalArgumentException("Aucun citoyen connecté !");
        }
        if (service==null) {
            throw new IllegalArgumentException("Le service est obligatoire !");
        }
        if (dateArrivee==null) {
            throw new IllegalArgumentException("La date d'arrivée est obligatoire !");
        }
        if (dateArrivee.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La date ne peut pas être dans le passé !");
        }

        if (heureArrivee==null) {
            throw new IllegalArgumentException("L'heure d'arrivée est obligatoire !");
        }
        if (LocalDateTime.of(dateArrivee, heureArrivee).isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Cette heure est déjà passée !");
        }

        try (Connection con = DatabaseConnection.getConnection()) {

            // 0-Refuser si ce citoyen a déjà un ticket actif
            String sqlDeja = "SELECT COUNT(*) FROM ticket "
                    + "WHERE citoyenId = ? AND serviceId = ? AND dateArrivee = ? "
                    + "AND statut IN ('EN_ATTENTE', 'APPELE', 'EN_COURS')";
            try (PreparedStatement ps = con.prepareStatement(sqlDeja)) {
                ps.setInt(1, citoyen.getId());
                ps.setInt(2, service.getId());
                ps.setString(3, dateArrivee.toString());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new IllegalStateException(
                                "Vous avez déjà un ticket pour ce service à cette date.");
                    }
                }
            }

            // 1-Compter les tickets déjà pris ce jour-là pour ce service
            String sqlCompte="SELECT COUNT(*) FROM ticket WHERE serviceId = ? AND dateArrivee = ?";
            int dejaPris=0;
            try (PreparedStatement ps=con.prepareStatement(sqlCompte)) {
                ps.setInt(1,service.getId());
                ps.setString(2,dateArrivee.toString());
                try (ResultSet rs=ps.executeQuery()) {
                    if (rs.next()) {
                        dejaPris=rs.getInt(1);
                    }
                }
            }
            int guichetId = choisirGuichet(con, service.getId(), dateArrivee);
            // 2-Créer le ticket en mémoire
            String numero=String.format("T%03d", dejaPris + 1);
            Ticket ticket=new TicketNormal(numero,citoyen,service,dateArrivee,heureArrivee);

            // 3-L'enregistrer dans la table
            String sqlInsert = """
                INSERT INTO ticket
                (numero, dateCreation, dateArrivee, statut, citoyenId, serviceId, guichetId, heureArrivee)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
            try (PreparedStatement ps = con.prepareStatement(sqlInsert)) {
                ps.setString(1, ticket.getNumero());
                ps.setString(2, ticket.getDateCreation().toString());
                ps.setString(3, ticket.getDateArrivee().toString());
                ps.setString(4, ticket.getStatut().name());
                ps.setInt(5, citoyen.getId());
                ps.setInt(6, service.getId());
                ps.setInt(7, guichetId);
                ps.setString(8, ticket.getHeureArrivee().toString());
                ps.executeUpdate();
            }

            return ticket;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la réservation : " + e.getMessage());
        }
    }
    // Guichet du service avec un agent et le moins de tickets actifs ce jour-là
    private int choisirGuichet(Connection con, int serviceId, LocalDate date) throws SQLException {
        String sql = """
        SELECT g.id
        FROM guichet g
        WHERE g.service_id = ? AND g.agent_id IS NOT NULL
        ORDER BY (SELECT COUNT(*) FROM ticket t
                  WHERE t.guichetId = g.id AND t.dateArrivee = ?
                    AND t.statut IN ('EN_ATTENTE', 'APPELE', 'EN_COURS')),
                 g.numero
        LIMIT 1
        """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, serviceId);
            ps.setString(2, date.toString());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new IllegalStateException(
                "Aucun guichet n'est disponible pour ce service pour le moment.");
    }

    // Position = nombre de tickets en attente (même service, même jour)
    public int calculerPosition(Ticket ticket) {
        String sql = """
        SELECT COUNT(*) FROM ticket
        WHERE dateArrivee = ? AND statut = 'EN_ATTENTE'
          AND guichetId = (SELECT guichetId FROM ticket
                           WHERE numero = ? AND serviceId = ? AND dateArrivee = ?)
        """;
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, ticket.getDateArrivee().toString());
            ps.setString(2, ticket.getNumero());
            ps.setInt(3, ticket.getService().getId());
            ps.setString(4, ticket.getDateArrivee().toString());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur de position : " + e.getMessage());
        }
    }


    public List<Ticket> consulterTickets(Citoyen citoyen) {

        if (citoyen == null) {
            throw new IllegalArgumentException("Aucun citoyen connecté !");
        }

        String sql = """
        SELECT numero, dateCreation, dateArrivee, heureArrivee, statut, serviceId
        FROM ticket
        WHERE citoyenId = ?
        ORDER BY dateArrivee DESC, heureArrivee DESC
        """;

        List<Ticket> tickets = new ArrayList<>();

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, citoyen.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int serviceId = rs.getInt("serviceId");
                    String nom = new ServiceService().lister().stream()
                            .filter(s -> s.getId() == serviceId)
                            .map(Service::getNom)
                            .findFirst()
                            .orElse("Service " + serviceId);
                    Service service = new Service(serviceId, nom);

                    tickets.add(new TicketNormal(
                            rs.getString("numero"),
                            citoyen,
                            service,
                            LocalDateTime.parse(rs.getString("dateCreation")),
                            LocalDate.parse(rs.getString("dateArrivee")),
                            LocalTime.parse(rs.getString("heureArrivee")),
                            rs.getString("statut")));}}
        } catch (SQLException e) {throw new RuntimeException("Erreur de lecture des tickets : " + e.getMessage());}

        // Classement selon la priorité des tickets
        trierTicketsParPriorite(tickets);

        return tickets;
    }
    //TEMPORAIRE:à remplacer par la table service d'Eya
    private String nomDuService(int id) {
        return switch (id) {
            case 1 -> "Passeport";
            case 2 -> "Carte d'identité";
            case 3 -> "Acte de naissance";
            default -> "Service " + id;};
    }

    public void annulerTicket(Ticket ticket) {

        if (ticket == null) {
            throw new IllegalArgumentException("Aucun ticket sélectionné !");
        }
        if (ticket.getStatut() != StatutTicket.EN_ATTENTE) {
            throw new IllegalStateException("Seul un ticket en attente peut être annulé.");
        }

        String sql = """
        UPDATE ticket SET statut = ?
        WHERE numero = ? AND serviceId = ? AND dateArrivee = ?
        AND statut = 'EN_ATTENTE'
        """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, StatutTicket.ANNULE.name());
            ps.setString(2, ticket.getNumero());
            ps.setInt(3, ticket.getService().getId());
            ps.setString(4, ticket.getDateArrivee().toString());

            if (ps.executeUpdate() == 0) {
                throw new IllegalStateException("Ce ticket ne peut plus être annulé.");
            }
            Annulable actionAnnulation = ticket;
            actionAnnulation.annuler();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'annulation : " + e.getMessage());
        }
    }
    public String guichetDuTicket(Ticket ticket) {
        String sql = """
        SELECT g.numero, g.nom
        FROM ticket t
        JOIN guichet g ON g.id = t.guichetId
        WHERE t.numero = ? AND t.serviceId = ? AND t.dateArrivee = ?
        """;
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, ticket.getNumero());
            ps.setInt(2, ticket.getService().getId());
            ps.setString(3, ticket.getDateArrivee().toString());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) + " - " + rs.getString(2) : "non affecté";
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur de lecture du guichet : " + e.getMessage());
        }
    }
    public double obtenirPriorite(Priorisable ticket) {
        return ticket.calculerPriorite();
    }
    // Classement des tickets selon leur priorité
    public void trierTicketsParPriorite(List<Ticket> tickets) {

        tickets.sort((t1, t2) ->
                Double.compare(
                        obtenirPriorite(t2),
                        obtenirPriorite(t1)
                )
        );
    }
}