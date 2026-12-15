package dourek.Service;

import dourek.database.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceTicketAdmin {

    public record LigneTicketAdmin(int id, String numero, String citoyen,
                                   int serviceId, String service,
                                   String date, String heure, String statut) { }

    public record ServiceChoix(int id, String nom) {
        @Override public String toString() { return nom; }
    }

    public record GuichetChoix(int id, String libelle, int serviceId) {
        @Override public String toString() { return libelle; }
    }

    // Tous les tickets, avec le nom du citoyen et du service
    public List<LigneTicketAdmin> listerTous() {
        String sql = """
            SELECT t.id, t.numero, u.nom, t.serviceId, s.nom,
                   t.dateArrivee, t.heureArrivee, t.statut
            FROM ticket t
            LEFT JOIN utilisateur u ON u.id = t.citoyenId
            LEFT JOIN service s ON s.id = t.serviceId
            ORDER BY t.dateArrivee, t.heureArrivee
            """;
        List<LigneTicketAdmin> tickets = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                tickets.add(new LigneTicketAdmin(rs.getInt(1), rs.getString(2),
                        rs.getString(3), rs.getInt(4), rs.getString(5),
                        rs.getString(6), rs.getString(7), rs.getString(8)));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur de lecture : " + e.getMessage());
        }
        return tickets;
    }

    // Pour remplir la ComboBox des services
    public List<ServiceChoix> listerServices() {
        List<ServiceChoix> services = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT id, nom FROM service ORDER BY nom");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                services.add(new ServiceChoix(rs.getInt(1), rs.getString(2)));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur de lecture : " + e.getMessage());
        }
        return services;
    }

    // Pour remplir la ComboBox des guichets
    public List<GuichetChoix> listerGuichets() {
        List<GuichetChoix> guichets = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT id, numero, nom, service_id FROM guichet ORDER BY numero");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                guichets.add(new GuichetChoix(rs.getInt(1),
                        rs.getString(2) + " - " + rs.getString(3), rs.getInt(4)));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur de lecture : " + e.getMessage());
        }
        return guichets;
    }
}
