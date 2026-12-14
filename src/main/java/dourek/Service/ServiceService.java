package dourek.Service;

import dourek.database.DatabaseConnection;
import dourek.model.service.Service;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceService {

    // US-2.1 : créer
    public void creer(Service s) {
        executer("INSERT INTO service (nom) VALUES (?)", s.getNom());
    }

    // US-2.2 : lister
    public List<Service> lister() {
        List<Service> liste = new ArrayList<>();
        String sql = "SELECT id, nom FROM service ORDER BY nom";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(new Service(rs.getInt("id"), rs.getString("nom")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur de lecture : " + e.getMessage());
        }
        return liste;
    }

    // US-2.3 : modifier
    public void modifier(Service s) {
        executer("UPDATE service SET nom = ? WHERE id = ?", s.getNom(), s.getId());
    }

    // US-2.4 : supprimer (refusé si des guichets ou des tickets sont liés)
    public void supprimer(int id) {
        if (compter("guichet", "service_id", id) > 0) {
            throw new IllegalStateException(
                    "Suppression refusée : des guichets sont liés à ce service.");
        }
        if (compter("ticket", "serviceId", id) > 0) {
            throw new IllegalStateException(
                    "Suppression refusée : des tickets sont liés à ce service.");
        }
        executer("DELETE FROM service WHERE id = ?", id);
    }

    private int compter(String table, String colonne, int serviceId) {
        String existe = "SELECT 1 FROM sqlite_master WHERE type = 'table' AND name = ?";
        String compte = "SELECT COUNT(*) FROM " + table + " WHERE " + colonne + " = ?";
        try (Connection con = DatabaseConnection.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement(existe)) {
                ps.setString(1, table);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return 0; // la table n'est pas encore créée
                    }
                }
            }
            try (PreparedStatement ps = con.prepareStatement(compte)) {
                ps.setInt(1, serviceId);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? rs.getInt(1) : 0;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur : " + e.getMessage());
        }
    }

    private void executer(String sql, Object... params) {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            if (e.getMessage().contains("service.nom")) {
                throw new IllegalArgumentException("Ce service existe déjà !");
            }
            throw new RuntimeException("Erreur : " + e.getMessage());
        }
    }
}
