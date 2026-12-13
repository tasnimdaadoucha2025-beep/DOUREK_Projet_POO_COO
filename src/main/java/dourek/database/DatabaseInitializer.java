package dourek.database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {
    public static void initialize() {

        String sql = """
            CREATE TABLE IF NOT EXISTS utilisateur (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nom TEXT NOT NULL,
                email TEXT NOT NULL UNIQUE,
                motDePasse TEXT NOT NULL,
                role TEXT NOT NULL CHECK (
                    role IN ('CITOYEN', 'AGENT', 'ADMINISTRATEUR')
                ),
                age INTEGER,
                estHandicape BOOLEAN DEFAULT 0
            );
        """;
        String sqlTicket = """
            CREATE TABLE IF NOT EXISTS ticket (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                numero TEXT NOT NULL,
                dateCreation TEXT NOT NULL,
                dateArrivee TEXT NOT NULL,
                statut TEXT NOT NULL DEFAULT 'EN_ATTENTE' CHECK (
                    statut IN ('EN_ATTENTE', 'APPELE', 'EN_COURS',
                               'CLOTURE', 'ANNULE', 'ABSENT')
                ),
                citoyenId INTEGER NOT NULL,
                serviceId INTEGER NOT NULL,
                guichetId INTEGER,
                heureArrivee TEXT NOT NULL,
                UNIQUE (numero, serviceId, dateArrivee),
                FOREIGN KEY (citoyenId) REFERENCES utilisateur(id)
            );
        """;

        try (Connection con = DatabaseConnection.getConnection();
             Statement stmt = con.createStatement()) {

            stmt.execute(sql);
            stmt.execute(sqlTicket);

            System.out.println("Table utilisateur créée avec succès !");

        } catch (SQLException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }
}
