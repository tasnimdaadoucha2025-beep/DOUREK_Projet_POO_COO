
package dourek.controller;

import dourek.Service.Session;
import dourek.database.DatabaseConnection;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javafx.event.ActionEvent;

public class ProfilAdministrateurController {

    @FXML
    private TextField nomField;

    @FXML
    private TextField prenomField;

    @FXML
    private TextField emailField;

    @FXML
    private TextField roleField;

    @FXML
    private PasswordField ancienMotDePasseField;

    @FXML
    private PasswordField nouveauMotDePasseField;

    @FXML
    private PasswordField confirmationMotDePasseField;

    @FXML
    private Label messageLabel;

    private String emailConnecte;

    // Recevoir l'email de l'utilisateur connecté
    public void setEmailConnecte(String email) {
        this.emailConnecte = email;
        chargerProfil();
    }
    @FXML
    public void initialize() {

        emailConnecte = Session.getEmailAdministrateurConnecte();

        if (emailConnecte != null) {
            chargerProfil();
        } else {
            messageLabel.setText("Aucun administrateur connecté.");
        }
    }

    // Charger le profil depuis SQLite
    private void chargerProfil() {

        if (emailConnecte == null || emailConnecte.isBlank()) {
            messageLabel.setText("Aucun utilisateur connecté.");
            return;
        }

        String sql = """
                SELECT nom, prenom, email, role
                FROM utilisateur
                WHERE email = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, emailConnecte);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    nomField.setText(rs.getString("nom"));
                    prenomField.setText(rs.getString("prenom"));
                    emailField.setText(rs.getString("email"));
                    roleField.setText(rs.getString("role"));

                } else {
                    messageLabel.setText("Utilisateur introuvable.");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            messageLabel.setText(
                    "Erreur lors du chargement du profil.");
        }
    }

    // Modifier le profil
    @FXML
    private void modifierProfil() {

        String nom = nomField.getText().trim();
        String prenom = prenomField.getText().trim();
        String email = emailField.getText().trim();

        String ancienMotDePasse =
                ancienMotDePasseField.getText();

        String nouveauMotDePasse =
                nouveauMotDePasseField.getText();

        String confirmation =
                confirmationMotDePasseField.getText();

        if (nom.isEmpty() || prenom.isEmpty() || email.isEmpty()) {
            afficherErreur("Veuillez remplir tous les champs.");
            return;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            afficherErreur("Adresse email invalide.");
            return;
        }

        boolean changementMotDePasse =
                !nouveauMotDePasse.isEmpty();

        if (changementMotDePasse) {

            if (ancienMotDePasse.isEmpty()) {
                afficherErreur(
                        "Veuillez saisir votre ancien mot de passe.");
                return;
            }

            if (!nouveauMotDePasse.equals(confirmation)) {
                afficherErreur(
                        "Les mots de passe ne correspondent pas.");
                return;
            }

            if (nouveauMotDePasse.length() < 6) {
                afficherErreur(
                        "Le mot de passe doit contenir au moins 6 caractères.");
                return;
            }
        }

        try (Connection connection = DatabaseConnection.getConnection()) {

            // Vérifier l'ancien mot de passe
            if (changementMotDePasse) {

                String sqlVerification = """
                        SELECT motDePasse
                        FROM utilisateur
                        WHERE email = ?
                        """;

                try (PreparedStatement ps =
                             connection.prepareStatement(sqlVerification)) {

                    ps.setString(1, emailConnecte);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            afficherErreur(
                                    "Utilisateur introuvable.");
                            return;
                        }

                        String motDePasseEnregistre =
                                rs.getString("motDePasse");

                        if (!ancienMotDePasse.equals(
                                motDePasseEnregistre)) {

                            afficherErreur(
                                    "Ancien mot de passe incorrect.");
                            return;
                        }
                    }
                }
            }

            // Mise à jour des informations
            String sql;

            if (changementMotDePasse) {

                sql = """
                        UPDATE utilisateur
                        SET nom = ?,
                            prenom = ?,
                            email = ?,
                            motDePasse = ?
                        WHERE email = ?
                        """;

            } else {

                sql = """
                        UPDATE utilisateur
                        SET nom = ?,
                            prenom = ?,
                            email = ?
                        WHERE email = ?
                        """;
            }

            try (PreparedStatement ps =
                         connection.prepareStatement(sql)) {

                ps.setString(1, nom);
                ps.setString(2, prenom);
                ps.setString(3, email);

                if (changementMotDePasse) {
                    ps.setString(4, nouveauMotDePasse);
                    ps.setString(5, emailConnecte);
                } else {
                    ps.setString(4, emailConnecte);
                }

                int resultat = ps.executeUpdate();

                if (resultat > 0) {

                    // Actualiser l'email de l'utilisateur connecté
                    emailConnecte = email;
                    Session.setEmailAdministrateurConnecte(email);

                    afficherSucces(
                            "Profil modifié avec succès !");

                    viderChampsMotDePasse();

                } else {
                    afficherErreur(
                            "Aucune modification effectuée.");
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();

            afficherErreur(
                    "Erreur lors de la modification. "
                            + "Vérifiez que cet email n'est pas déjà utilisé.");
        }
    }

    // Annuler les modifications
    @FXML
    private void annulerModifications() {

        chargerProfil();
        viderChampsMotDePasse();

        messageLabel.setText("");
    }

    // Vider les champs de mot de passe
    private void viderChampsMotDePasse() {

        ancienMotDePasseField.clear();
        nouveauMotDePasseField.clear();
        confirmationMotDePasseField.clear();
    }

    // Afficher une erreur
    private void afficherErreur(String message) {

        messageLabel.setText(message);
        messageLabel.setStyle(
                "-fx-text-fill: #D9534F;"
                        + "-fx-font-size: 14px;");
    }

    // Afficher un succès
    private void afficherSucces(String message) {

        messageLabel.setText(message);
        messageLabel.setStyle(
                "-fx-text-fill: #28A745;"
                        + "-fx-font-size: 14px;");
    }
    // Navigation vers Dashboard
    @FXML
    private void ouvrirDashboard(ActionEvent event) {
        NavigationAdmin.ouvrir(event, "DashboardView.fxml");
    }

    // Navigation vers Services
    @FXML
    private void ouvrirServices(ActionEvent event) {
        NavigationAdmin.ouvrir(event, "ServiceView.fxml");
    }

    // Navigation vers Tickets
    @FXML
    private void handleTickets(ActionEvent event) {
        NavigationAdmin.ouvrir(event, "ListeTicketsView.fxml");
    }

    // Navigation vers Guichets
    @FXML
    private void ouvrirGuichets(ActionEvent event) {
        NavigationAdmin.ouvrir(event, "GuichetView.fxml");
    }

    // Navigation vers Agents
    @FXML
    private void ouvrirAgents(ActionEvent event) {
        NavigationAdmin.ouvrir(event, "ListeAgentsView.fxml");
    }

    // Déconnexion
    @FXML
    private void deconnecter(ActionEvent event) {
        NavigationAdmin.ouvrir(event, "ConnexionView.fxml");
    }
}
