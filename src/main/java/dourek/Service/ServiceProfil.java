package dourek.Service;

import dourek.database.DatabaseConnection;
import dourek.model.utilisateur.Citoyen;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ServiceProfil {

    public Citoyen chargerCitoyenParEmail(String email) {
        String sql = """
            SELECT id, nom, prenom, email, motDePasse, age, estHandicape
            FROM utilisateur
            WHERE email = ? AND role = 'CITOYEN'
            """;

        try (Connection con=DatabaseConnection.getConnection();
             PreparedStatement ps=con.prepareStatement(sql)) {

            ps.setString(1,email);

            try (ResultSet rs=ps.executeQuery()) {
                if (rs.next()) {
                    return new Citoyen(
                            rs.getInt("id"),
                            rs.getString("nom"),
                            rs.getString("prenom"),
                            rs.getString("email"),
                            rs.getString("motDePasse"),
                            rs.getInt("age"),
                            rs.getBoolean("estHandicape"));
                }
                return null;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur de lecture du profil : " + e.getMessage());
        }
    }
}