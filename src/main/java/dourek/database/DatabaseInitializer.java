package dourek.database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;

public class DatabaseInitializer {

    public static void initialize() {

        String sql = """
            CREATE TABLE IF NOT EXISTS utilisateur (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nom TEXT NOT NULL,
                prenom TEXT,
                email TEXT NOT NULL UNIQUE,
                motDePasse TEXT NOT NULL,
                role TEXT NOT NULL CHECK (
                    role IN ('CITOYEN', 'AGENT', 'ADMINISTRATEUR')
                ),
                age INTEGER,
                estHandicape BOOLEAN DEFAULT 0
            );
            """;

        String sqlGuichet = """
            CREATE TABLE IF NOT EXISTS guichet (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                numero INTEGER NOT NULL UNIQUE,
                nom TEXT NOT NULL,
                service_id INTEGER NOT NULL REFERENCES service(id),
                agent_id INTEGER UNIQUE REFERENCES utilisateur(id)
            );
            """;
        String sqlService = """
            CREATE TABLE IF NOT EXISTS service (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nom TEXT NOT NULL UNIQUE
            );
            """;

        try (Connection con = DatabaseConnection.getConnection();
             Statement stmt = con.createStatement()) {

            // Création des tables si elles n'existent pas
            stmt.execute(sql);
            stmt.execute(sqlService);
            stmt.execute(sqlGuichet);

            // Vérifier si la colonne prenom existe
            boolean colonnePrenomExiste = false;

            try (ResultSet rs = stmt.executeQuery(
                    "PRAGMA table_info(utilisateur)")) {

                while (rs.next()) {
                    if ("prenom".equals(rs.getString("name"))) {
                        colonnePrenomExiste = true;
                        break;
                    }
                }
            }

            // Ajouter la colonne uniquement si elle n'existe pas
            if (!colonnePrenomExiste) {
                stmt.executeUpdate(
                        "ALTER TABLE utilisateur ADD COLUMN prenom TEXT"
                );

                System.out.println(
                        "Colonne prenom ajoutée avec succès !");
            }

            System.out.println(
                    "Table utilisateur créée avec succès !");

            System.out.println(
                    "Table guichet créée avec succès !");

        } catch (SQLException e) {
            System.out.println("Erreur : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
