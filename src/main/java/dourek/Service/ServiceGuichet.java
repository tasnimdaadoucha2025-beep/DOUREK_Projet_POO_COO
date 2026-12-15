package dourek.Service;

import dourek.database.DatabaseConnection;
import dourek.model.guichet.Guichet;
import dourek.model.guichet.Guichet.Option;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceGuichet {

    // US-3.1 : créer
    public void creer(Guichet g) {
        executer("INSERT INTO guichet (numero, nom, service_id, agent_id) VALUES (?, ?, ?, ?)",
                g.getNumero(), g.getNom(), g.getServiceId(), g.getAgentId());
    }

    // US-3.2 : lister
    public List<Guichet> lister() {
        List<Guichet> liste = new ArrayList<>();
        String sql = "SELECT id, numero, nom, service_id, agent_id FROM guichet ORDER BY numero";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(new Guichet(rs.getInt("id"), rs.getInt("numero"), rs.getString("nom"),
                        rs.getInt("service_id"), rs.getInt("agent_id")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur de lecture : " + e.getMessage());
        }
        return liste;
    }

    // US-3.3 : modifier
    public void modifier(Guichet g) {
        executer("UPDATE guichet SET numero = ?, nom = ?, service_id = ?, agent_id = ? WHERE id = ?",
                g.getNumero(), g.getNom(), g.getServiceId(), g.getAgentId(), g.getId());
    }

    // US-3.4 : supprimer (refusé si des tickets sont en attente ou en cours)
    public void supprimer(int id) {
        if (aDesTicketsActifs(id)) {
            throw new IllegalStateException(
                    "Suppression refusée : des tickets sont en attente ou en cours.");
        }
        executer("DELETE FROM guichet WHERE id = ?", id);
    }

    public List<Option> listerServices() {
        return listerOptions("SELECT id, nom FROM service ORDER BY nom");
    }

    public List<Option> listerAgents() {
        return listerOptions("SELECT id, TRIM(COALESCE(prenom || ' ', '') || nom) "
                + "FROM utilisateur WHERE role = 'AGENT' ORDER BY nom");
    }

    private boolean aDesTicketsActifs(int guichetId) {
        String existe = "SELECT 1 FROM sqlite_master WHERE type = 'table' AND name = 'ticket'";
        String compte = "SELECT COUNT(*) FROM ticket WHERE guichetId = ? "
                + "AND statut IN ('EN_ATTENTE', 'APPELE', 'EN_COURS')";
        try (Connection con = DatabaseConnection.getConnection()) {
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(existe)) {
                if (!rs.next()) {
                    return false; // la table ticket n'est pas encore créée
                }
            }
            try (PreparedStatement ps = con.prepareStatement(compte)) {
                ps.setInt(1, guichetId);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() && rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur : " + e.getMessage());
        }
    }

    private List<Option> listerOptions(String sql) {
        List<Option> liste = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(new Option(rs.getInt(1), rs.getString(2)));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur de lecture : " + e.getMessage());
        }
        return liste;
    }

    private void executer(String sql, Object... params) {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            String m = e.getMessage();
            if (m.contains("guichet.numero")) {
                throw new IllegalArgumentException("Ce numéro de guichet existe déjà !");
            }
            if (m.contains("guichet.agent_id")) {
                throw new IllegalArgumentException("Cet agent a déjà un guichet !");
            }
            throw new RuntimeException("Erreur : " + m);
        }
    }
}