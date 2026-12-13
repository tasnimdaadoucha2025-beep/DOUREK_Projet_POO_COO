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

        String sqlGuichet = """
                CREATE TABLE IF NOT EXISTS guichet (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    numero INTEGER NOT NULL UNIQUE,
                    nom TEXT NOT NULL,
                    service_id INTEGER NOT NULL REFERENCES service(id),
                    agent_id INTEGER UNIQUE REFERENCES utilisateur(id)
                );
            """;

        try (Connection con = DatabaseConnection.getConnection();
             Statement stmt = con.createStatement()) {

            stmt.execute(sql);
            stmt.execute(sqlGuichet);


            System.out.println("Table utilisateur créée avec succès !");
            System.out.println("Table guichet créée avec succès !");


        } catch (SQLException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }
}
