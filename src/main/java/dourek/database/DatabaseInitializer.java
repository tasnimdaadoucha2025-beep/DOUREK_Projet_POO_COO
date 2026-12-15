package dourek.database;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.PreparedStatement;

public class DatabaseInitializer {

    public static void initialize() {
        System.out.println(">>> DatabaseInitializer appelé !");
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
            System.out.println("Base SQLite utilisée : "
                    + con.getMetaData().getURL());
            System.out.println("Chemin absolu : "
                    + new java.io.File("dourek.db").getAbsolutePath());
            // Création des tables si elles n'existent pas
            stmt.execute(sql);
            stmt.execute(sqlService);
            System.out.println(">>> Table service créée !");
            stmt.execute(sqlGuichet);
            stmt.execute(sqlTicket);

            // Services de la la municipalité (ajoutés une seule fois, sans doublons)
            String[] servicesmunicipalite = {
                    "État civil",
                    "Légalisation de signature",
                    "Copie conforme",
                    "Certificat de résidence",
                    "Certificat de vie",
                    "Permis de bâtir",
                    "Patente et taxes municipales",
                    "Occupation du domaine public"
            };
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT OR IGNORE INTO service (nom) VALUES (?)")) {
                for (String nom : servicesmunicipalite) {
                    ps.setString(1, nom);
                    ps.executeUpdate();
                }
            }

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

            System.out.println("Tables utilisateur, guichet et ticket prêtes !");

        } catch (SQLException e) {
            System.out.println("Erreur : " + e.getMessage());
            e.printStackTrace();
        }
    }
}