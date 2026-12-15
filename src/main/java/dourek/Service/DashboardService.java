package dourek.Service;

import dourek.database.DatabaseConnection;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;

public class DashboardService {

    // Compte combien de tickets il y a pour chaque statut (EN_ATTENTE, TERMINE, ANNULE).
    public Map<String, Integer> ticketsParStatut() throws SQLException {
        return compter(
                "SELECT statut, COUNT(*) FROM ticket GROUP BY statut");
    }

    // Compte combien de tickets il y a pour chaque service, et affiche 0 si un service n'en a aucun.
    public Map<String, Integer> ticketsParService() throws SQLException {
        return compter(
                "SELECT s.nom, COUNT(t.id) " +
                        "FROM service s " +
                        "LEFT JOIN ticket t ON t.serviceId = s.id " +
                        "GROUP BY s.id, s.nom " +
                        "ORDER BY s.nom");
    }

    // Compte combien de tickets ont été pris chaque jour, du plus ancien au plus récent.
    public Map<String, Integer> ticketsParJour() throws SQLException {
        return compter(
                "SELECT date(dateArrivee) AS jour, COUNT(*) " +
                        "FROM ticket " +
                        "GROUP BY jour " +
                        "ORDER BY jour"
        );
    }

    // Donne le nombre total de tickets enregistrés dans la base.
    public int totalTickets() throws SQLException {
        return compterUn("SELECT COUNT(*) FROM ticket");
    }

    // Donne le nombre d'agents affectés à un guichet.
    public int agentsActifs() throws SQLException {
        return compterUn(
                "SELECT COUNT(DISTINCT agent_id) FROM guichet " +
                        "WHERE agent_id IS NOT NULL"
        );
    }

    // Ouvre la connexion à la base dourek.db, ou lance une erreur claire si elle échoue.
    private Connection ouvrir() throws SQLException {
        Connection con = DatabaseConnection.getConnection();
        if (con == null) {
            throw new SQLException("Connexion à la base de données impossible");
        }
        return con;
    }

    // Envoie une requête qui renvoie plusieurs lignes (nom et nombre) et les range dans une Map.
    private Map<String, Integer> compter(String sql) throws SQLException {
        Map<String, Integer> resultat = new LinkedHashMap<>();

        try (Connection con = ouvrir();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                resultat.put(rs.getString(1), rs.getInt(2));
            }
        }
        return resultat;
    }

    // Envoie une requête qui renvoie un seul nombre et le donne, ou 0 s'il n'y a pas de réponse.
    private int compterUn(String sql) throws SQLException {
        try (Connection con = ouvrir();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}