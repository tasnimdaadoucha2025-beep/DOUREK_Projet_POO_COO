
package dourek.controller;

import dourek.Service.ServiceAuthentification;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import dourek.model.utilisateur.Citoyen;
import dourek.Service.Session;
import java.io.IOException;

public class ConnexionController {

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField motDePasseField;

    @FXML
    private Label messageLabel;

    private ServiceAuthentification serviceAuthentification =
            new ServiceAuthentification();

    @FXML
    public void handleConnexion() {

        // Récupération des informations saisies
        String email = emailField.getText().trim();
        String motDePasse = motDePasseField.getText();

        // Vérification des champs
        if (email.isEmpty() || motDePasse.isEmpty()) {
            messageLabel.setText(
                    "Veuillez remplir tous les champs.");
            return;
        }

        // Vérification de l'authentification
        String role = serviceAuthentification.authentifier(
                email, motDePasse
        );

        // Si l'authentification échoue
        if (role == null) {
            messageLabel.setText(
                    "Email ou mot de passe incorrect.");
            return;
        }
        // Récupération et stockage du citoyen connecté
        if (role.equals("CITOYEN")) {

            Citoyen citoyen = serviceAuthentification
                    .getCitoyenByEmail(email);

            if (citoyen == null) {
                messageLabel.setText(
                        "Impossible de récupérer les informations du citoyen.");
                return;
            }

            Session.setCitoyenConnecte(citoyen);
        }

        try {

            FXMLLoader loader;
            String titre;

            // Redirection selon le rôle
            if (role.equals("ADMINISTRATEUR")) {

                loader = new FXMLLoader(
                        getClass().getResource(
                                "/dourek/view/DashboardView.fxml"
                        )
                );

                titre = "DOUREK - Espace Administrateur";

            } else if (role.equals("AGENT")) {

                loader = new FXMLLoader(
                        getClass().getResource(
                                "/dourek/view/ProfilAgentView.fxml"
                        )
                );

                titre = "DOUREK - Profil Agent";

            } else if (role.equals("CITOYEN")) {

                loader = new FXMLLoader(
                        getClass().getResource(
                                "/dourek/view/ProfilView.fxml"
                        )
                );

                titre = "DOUREK - Espace Citoyen";

            } else {

                messageLabel.setText(
                        "Rôle utilisateur non reconnu."
                );
                return;
            }

            // Chargement de la vue
            Parent root = loader.load();

            // Transmission de l'email à l'agent
            if (role.equals("AGENT")) {

                ProfilAgentController controller =
                        loader.getController();

                controller.setEmailConnecte(email);
            }

// Enregistrement de l'email de l'administrateur connecté
            if (role.equals("ADMINISTRATEUR")) {

                Session.setEmailAdministrateurConnecte(email);
            }

            // Ouverture de la nouvelle interface
            Stage stage = (Stage) emailField
                    .getScene()
                    .getWindow();

            stage.setScene(new Scene(root));
            stage.setTitle(titre);
            stage.setMaximized(true);
            stage.show();

        } catch (IOException e) {

            e.printStackTrace();

            messageLabel.setText(
                    "Erreur lors de l'ouverture de l'espace utilisateur.");
        }
    }
}
