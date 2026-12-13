package dourek.Service;

import dourek.database.DatabaseConnection;
import dourek.model.service.Service;
import dourek.model.ticket.Ticket;
import dourek.model.ticket.TicketNormal;
import dourek.model.utilisateur.Citoyen;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class ServiceTicket {

    public Ticket reserverTicket(Citoyen citoyen, Service service, LocalDate dateArrivee) {

        // Vérifications
        if (citoyen == null) {
            throw new IllegalArgumentException("Aucun citoyen connecté !");
        }
        if (service == null) {
            throw new IllegalArgumentException("Le service est obligatoire !");
        }
        if (dateArrivee == null) {
            throw new IllegalArgumentException("La date d'arrivée est obligatoire !");
        }
        if (dateArrivee.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La date ne peut pas être dans le passé !");
        }

        try (Connection con = DatabaseConnection.getConnection()) {

            // 1. Compter les tickets déjà pris ce jour-là pour ce service
            String sqlCompte =
                    "SELECT COUNT(*) FROM ticket WHERE serviceId = ? AND dateArrivee = ?";
            int dejaPris = 0;
            try (PreparedStatement ps = con.prepareStatement(sqlCompte)) {
                ps.setInt(1, service.getId());
                ps.setString(2, dateArrivee.toString());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        dejaPris = rs.getInt(1);
                    }
                }
            }

            // 2. Créer le ticket en mémoire
            String numero = String.format("T%03d", dejaPris + 1);
            Ticket ticket = new TicketNormal(numero, citoyen, service, dateArrivee);

            // 3. L'enregistrer dans la table
            String sqlInsert = """
                INSERT INTO ticket
                (numero, dateCreation, dateArrivee, statut, citoyenId, serviceId)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
            try (PreparedStatement ps = con.prepareStatement(sqlInsert)) {
                ps.setString(1, ticket.getNumero());
                ps.setString(2, ticket.getDateCreation().toString());
                ps.setString(3, ticket.getDateArrivee().toString());
                ps.setString(4, ticket.getStatut().name());
                ps.setInt(5, citoyen.getId());
                ps.setInt(6, service.getId());
                ps.executeUpdate();
            }

            return ticket;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la réservation : " + e.getMessage());
        }
    }
}