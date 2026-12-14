package dourek.Service;

import dourek.database.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceTicketAgent {

    public record GuichetAgent(int id, String libelle, int serviceId, String serviceNom) { }

    public record LigneTicketAgent(int id, String numero, String citoyen,
                                   String date, String heure, String statut) { }

    // Guichet affecté à l'agent connecté (null si aucun)
    public GuichetAgent trouverGuichet(String emailAgent) {
        String sql = """
            SELECT g.id, g.numero, g.nom, g.service_id, s.nom
            FROM guichet g
            JOIN utilisateur u ON u.id = g.agent_id
            JOIN service s ON s.id = g.service_id
            WHERE u.email = ?
            """;
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, emailAgent);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new GuichetAgent(rs.getInt(1),
                            rs.getString(2) + " - " + rs.getString(3),
                            rs.getInt(4), rs.getString(5));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur de lecture du guichet : " + e.getMessage());
        }
        return null;
    }

    // Tickets du service du guichet, filtrables par statut et par date (null = pas de filtre)
    public List<LigneTicketAgent> listerTickets(GuichetAgent guichet, String statut, String date) {
        StringBuilder sql = new StringBuilder("""
            SELECT t.id, t.numero, u.nom, u.prenom, t.dateArrivee, t.heureArrivee, t.statut
            FROM ticket t
            LEFT JOIN utilisateur u ON u.id = t.citoyenId
            WHERE t.guichetId = ?
            """);
        if (statut != null) sql.append(" AND t.statut = ?");
        if (date != null)   sql.append(" AND t.dateArrivee = ?");
        sql.append(" ORDER BY t.dateArrivee, t.heureArrivee, t.id");

        List<LigneTicketAgent> liste = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            int i = 1;
            ps.setInt(i++, guichet.serviceId());
            if (statut != null) ps.setString(i++, statut);
            if (date != null)   ps.setString(i++, date);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String prenom = rs.getString(4);
                    String citoyen = rs.getString(3) + (prenom == null ? "" : " " + prenom);
                    liste.add(new LigneTicketAgent(rs.getInt(1), rs.getString(2), citoyen,
                            rs.getString(5), rs.getString(6), rs.getString(7)));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur de lecture des tickets : " + e.getMessage());
        }
        return liste;
    }

    // Clôturer un ticket (EN_ATTENTE / APPELE / EN_COURS -> CLOTURE)
    public void cloturer(GuichetAgent guichet, int ticketId) {
        changerStatut(guichet, ticketId, "CLOTURE");
    }

    // Déclarer le citoyen absent
    public void declarerAbsent(GuichetAgent guichet, int ticketId) {
        changerStatut(guichet, ticketId, "ABSENT");
    }

    // L'agent ne peut modifier que les tickets de son service, et jamais un ticket déjà terminé
    // L'agent ne peut modifier que les tickets de son guichet, et jamais un ticket déjà terminé
    private void changerStatut(GuichetAgent guichet, int ticketId, String nouveauStatut) {
        String sql = """
        UPDATE ticket SET statut = ?
        WHERE id = ? AND guichetId = ?
          AND statut IN ('EN_ATTENTE', 'APPELE', 'EN_COURS')
        """;
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nouveauStatut);
            ps.setInt(2, ticketId);
            ps.setInt(3, guichet.id());
            if (ps.executeUpdate() == 0) {
                throw new IllegalStateException(
                        "Ce ticket ne peut plus être modifié (déjà traité, annulé ou affecté à un autre guichet).");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la mise à jour : " + e.getMessage());
        }
    }
}