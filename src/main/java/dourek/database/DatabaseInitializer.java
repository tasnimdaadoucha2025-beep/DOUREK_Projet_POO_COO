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

        try (Connection con = DatabaseConnection.getConnection();
             Statement stmt = con.createStatement()) {

            stmt.execute(sql);

            System.out.println("Table utilisateur créée avec succès !");

        } catch (SQLException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }
}
