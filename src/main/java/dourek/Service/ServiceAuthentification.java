
package dourek.Service;

import dourek.database.DatabaseConnection;
import dourek.model.utilisateur.Citoyen;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ServiceAuthentification {

    // Authentification : récupération du rôle
    public String authentifier(String email, String motDePasse) {

        String sql = """
                SELECT role
                FROM utilisateur
                WHERE email = ? AND motDePasse = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setString(2, motDePasse);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getString("role");
                }

                return null;
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur lors de l'authentification : " + e.getMessage()
            );
        }
    }

    // Récupération de l'objet Citoyen connecté
    public Citoyen getCitoyenByEmail(String email) {

        String sql = """
                SELECT id, nom, prenom, email, motDePasse, age, estHandicape
                FROM utilisateur
                WHERE email = ? AND role = 'CITOYEN'
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new Citoyen(
                            rs.getInt("id"),
                            rs.getString("nom"),
                            rs.getString("prenom"),
                            rs.getString("email"),
                            rs.getString("motDePasse"),
                            rs.getInt("age"),
                            rs.getBoolean("estHandicape")
                    );
                }

                return null;
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur lors de la récupération du citoyen : "
                            + e.getMessage()
            );
        }
    }
}
