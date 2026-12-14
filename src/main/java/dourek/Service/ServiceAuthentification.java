package dourek.Service;

import dourek.database.DatabaseConnection;
import dourek.model.utilisateur.Administrateur;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ServiceAuthentification {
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




}
