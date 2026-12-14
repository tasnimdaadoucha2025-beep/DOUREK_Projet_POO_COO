package dourek.Service;

import dourek.database.DatabaseConnection;
import dourek.model.utilisateur.Citoyen;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ServiceInscription {
    public Citoyen inscrireCitoyen(
            String nom,
            String prenom,
            String email,
            String motDePasse,
            String confirmerMotDePasse,
            int age,
            boolean estHandicape) {

        // Vérifier le nom
        if (nom == null || nom.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom est obligatoire !");
        }
        // Vérifier le prénom
        if (prenom == null || prenom.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Le prénom est obligatoire !");
        }
        // Vérifier l'email
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Email invalide !");
        }

        // Vérifier le mot de passe
        if (motDePasse == null || motDePasse.trim().isEmpty()) {
            throw new IllegalArgumentException("Le mot de passe est obligatoire !");
        }
        if (!motDePasse.equals(confirmerMotDePasse)) {
            throw new IllegalArgumentException(
                    "Les mots de passe ne correspondent pas !"
            );
        }
        // Vérifier l'âge
        if (age <= 0) {
            throw new IllegalArgumentException("L'âge doit être positif !");
        }
        Citoyen citoyen = new Citoyen(
                0,
                nom,
                prenom,
                email,
                motDePasse,
                age,
                estHandicape
        );

        String sql = """
            INSERT INTO utilisateur
            (nom, prenom, email, motDePasse, role, age, estHandicape)
            VALUES (?, ?, ?, ?, 'CITOYEN', ?, ?)""";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql,
                     java.sql.Statement.RETURN_GENERATED_KEYS
             )) {

            // Remplir les paramètres de la requête SQL
            ps.setString(1, nom);
            ps.setString(2, prenom);
            ps.setString(3, email);
            ps.setString(4, motDePasse);
            ps.setInt(5, age);
            ps.setBoolean(6, estHandicape);

            // Exécuter l'insertion
            ps.executeUpdate();

            // Récupérer l'identifiant généré par SQLite
            try (java.sql.ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    citoyen.setId(rs.getInt(1));
                }
            }

            System.out.println("Citoyen inscrit avec succès !");

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur lors de l'inscription : " + e.getMessage()
            );
        }
        return citoyen;
    }
}
