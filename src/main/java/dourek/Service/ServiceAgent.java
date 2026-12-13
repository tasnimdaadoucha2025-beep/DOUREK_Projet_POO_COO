
package dourek.Service;

import dourek.database.DatabaseConnection;
import dourek.model.utilisateur.Agent;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

public class ServiceAgent {

    // Méthode pour créer un agent
    public void creerAgent(String nom, String email, String motDePasse)
            throws SQLException {

        String sql = """
                INSERT INTO utilisateur (nom, email, motDePasse, role)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nom);
            ps.setString(2, email);
            ps.setString(3, motDePasse);
            ps.setString(4, "AGENT");

            ps.executeUpdate();
        }
    }

    // Méthode pour afficher la liste des agents
    public List<Agent> afficherAgents() throws SQLException {

        List<Agent> agents = new ArrayList<>();

        String sql = """
                SELECT id, nom, email, motDePasse
                FROM utilisateur
                WHERE role = 'AGENT'
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Agent agent = new Agent(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("email"),
                        rs.getString("motDePasse")
                );

                agents.add(agent);
            }
        }

        return agents;
    }
}
