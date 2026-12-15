
package dourek.controller;

import dourek.database.DatabaseConnection;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ProfilAgentController {


    // CHAMPS DU PROFIL


    @FXML
    private TextField nomField;

    @FXML
    private TextField prenomField;

    @FXML
    private TextField emailField;

    @FXML
    private TextField roleField;

    @FXML
    private TextField guichetField;

    @FXML
    private TextField serviceField;


    // CHAMPS MOT DE PASSE


    @FXML
    private PasswordField ancienMotDePasseField;

    @FXML
    private PasswordField motDePasseField;

    @FXML
    private PasswordField confirmerMotDePasseField;

    // Email de l'agent connecté
    private String emailConnecte;



    // INITIALISATION DU PROFIL


    public void setEmailConnecte(String email) {
        this.emailConnecte = email;
        chargerProfil();
    }

    // CHARGER LES INFORMATIONS


    private void chargerProfil() {

        String sql = """
            SELECT u.nom,
                   u.prenom,
                   u.email,
                   g.numero,
                   g.nom AS nom_guichet,
                   s.nom AS nom_service
            FROM utilisateur u
            LEFT JOIN guichet g ON g.agent_id = u.id
            LEFT JOIN service s ON s.id = g.service_id
            WHERE u.email = ?
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, emailConnecte);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {

                nomField.setText(rs.getString("nom"));
                prenomField.setText(rs.getString("prenom"));
                emailField.setText(rs.getString("email"));

                roleField.setText("AGENT");

                String numero = rs.getString("numero");
                String nomGuichet = rs.getString("nom_guichet");
                String nomService = rs.getString("nom_service");

                if (numero != null) {
                    guichetField.setText(
                            numero + " - " + nomGuichet
                    );
                } else {
                    guichetField.setText(
                            "Aucun guichet affecté"
                    );
                }

                if (nomService != null) {
                    serviceField.setText(nomService);
                } else {
                    serviceField.setText(
                            "Aucun service affecté"
                    );
                }

            } else {

                afficherMessage(
                        Alert.AlertType.ERROR,
                        "Erreur",
                        "Agent introuvable."
                );
            }

        } catch (Exception e) {

            afficherMessage(
                    Alert.AlertType.ERROR,
                    "Erreur",
                    "Impossible de charger le profil : "
                            + e.getMessage()
            );
        }
    }



    // MODIFIER LES INFORMATIONS PERSONNELLES


    @FXML
    private void modifierProfil() {

        String nouveauNom = nomField.getText().trim();
        String nouveauPrenom = prenomField.getText().trim();
        String nouvelEmail = emailField.getText().trim();

        if (nouveauNom.isEmpty()
                || nouveauPrenom.isEmpty()
                || nouvelEmail.isEmpty()) {

            afficherMessage(
                    Alert.AlertType.WARNING,
                    "Champs obligatoires",
                    "Veuillez remplir le nom, le prénom et l'email."
            );
            return;
        }

        String sql = """
            UPDATE utilisateur
            SET nom = ?, prenom = ?, email = ?
            WHERE email = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nouveauNom);
            stmt.setString(2, nouveauPrenom);
            stmt.setString(3, nouvelEmail);
            stmt.setString(4, emailConnecte);

            int lignesModifiees = stmt.executeUpdate();

            if (lignesModifiees > 0) {

                emailConnecte = nouvelEmail;

                afficherMessage(
                        Alert.AlertType.INFORMATION,
                        "Succès",
                        "Votre profil a été modifié avec succès."
                );

                chargerProfil();

            } else {

                afficherMessage(
                        Alert.AlertType.WARNING,
                        "Attention",
                        "Aucune modification effectuée."
                );
            }

        } catch (Exception e) {

            afficherMessage(
                    Alert.AlertType.ERROR,
                    "Erreur",
                    "Erreur lors de la modification : "
                            + e.getMessage()
            );
        }
    }



    // MODIFIER LE MOT DE PASSE


    @FXML
    private void modifierMotDePasse() {

        String ancienMotDePasse =
                ancienMotDePasseField.getText();

        String nouveauMotDePasse =
                motDePasseField.getText();

        String confirmation =
                confirmerMotDePasseField.getText();

        // Vérification des champs
        if (ancienMotDePasse.isEmpty()
                || nouveauMotDePasse.isEmpty()
                || confirmation.isEmpty()) {

            afficherMessage(
                    Alert.AlertType.WARNING,
                    "Champs obligatoires",
                    "Veuillez remplir tous les champs."
            );
            return;
        }

        // Vérification de la confirmation
        if (!nouveauMotDePasse.equals(confirmation)) {

            afficherMessage(
                    Alert.AlertType.WARNING,
                    "Erreur",
                    "Les nouveaux mots de passe ne correspondent pas."
            );
            return;
        }

        // Vérification de l'ancien mot de passe
        String sqlVerification = """
            SELECT motDePasse
            FROM utilisateur
            WHERE email = ?
            """;

        String sqlModification = """
            UPDATE utilisateur
            SET motDePasse = ?
            WHERE email = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmtVerification =
                     conn.prepareStatement(sqlVerification)) {

            stmtVerification.setString(1, emailConnecte);

            ResultSet rs = stmtVerification.executeQuery();

            if (rs.next()) {

                String motDePasseEnregistre =
                        rs.getString("motDePasse");

                if (!ancienMotDePasse.equals(
                        motDePasseEnregistre)) {

                    afficherMessage(
                            Alert.AlertType.ERROR,
                            "Erreur",
                            "L'ancien mot de passe est incorrect."
                    );
                    return;
                }

                // Mise à jour du mot de passe
                try (PreparedStatement stmtModification =
                             conn.prepareStatement(sqlModification)) {

                    stmtModification.setString(
                            1, nouveauMotDePasse
                    );

                    stmtModification.setString(
                            2, emailConnecte
                    );

                    stmtModification.executeUpdate();
                }

                // Vider les champs
                annulerModificationsMotDePasse();

                afficherMessage(
                        Alert.AlertType.INFORMATION,
                        "Succès",
                        "Votre mot de passe a été modifié avec succès."
                );

            } else {

                afficherMessage(
                        Alert.AlertType.ERROR,
                        "Erreur",
                        "Agent introuvable."
                );
            }

        } catch (Exception e) {

            afficherMessage(
                    Alert.AlertType.ERROR,
                    "Erreur",
                    "Erreur lors de la modification du mot de passe : "
                            + e.getMessage()
            );
        }
    }



    // ANNULER LA MODIFICATION DU MOT DE PASSE


    @FXML
    private void annulerModificationsMotDePasse() {

        ancienMotDePasseField.clear();
        motDePasseField.clear();
        confirmerMotDePasseField.clear();
    }



    // BOUTON MON PROFIL


    @FXML
    private void afficherProfil() {

        // L'agent est déjà sur la page Mon profil.
        chargerProfil();
    }



    // BOUTON MES TICKETS


    @FXML
    private void ouvrirMesTickets() {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/dourek/view/MesTicketsAgentView.fxml"));

            Parent root = loader.load();

            MesTicketsAgentController controller = loader.getController();
            controller.setEmailConnecte(emailConnecte);

            nomField.getScene().setRoot(root);

        } catch (IOException e) {

            afficherMessage(
                    Alert.AlertType.ERROR,
                    "Erreur",
                    "Impossible d'ouvrir Mes tickets : " + e.getMessage()
            );
        }
    }



    // DECONNEXION


    @FXML
    private void deconnexion() {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/dourek/view/ConnexionView.fxml"
                    )
            );

            Parent root = loader.load();

            Scene scene = new Scene(root);

            Stage stage = (Stage) nomField
                    .getScene()
                    .getWindow();

            stage.setScene(scene);
            stage.setTitle("DOUREK - Connexion");
            stage.setMaximized(true);
            stage.show();

        } catch (IOException e) {

            afficherMessage(
                    Alert.AlertType.ERROR,
                    "Erreur",
                    "Impossible de revenir à la connexion : "
                            + e.getMessage()
            );
        }
    }



    // AFFICHER LES MESSAGES


    private void afficherMessage(
            Alert.AlertType type,
            String titre,
            String message) {

        Alert alert = new Alert(type);

        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}
