package dourek.Service;

import dourek.model.utilisateur.Citoyen;

public class Session {
    private static Citoyen citoyenConnecte;

    public static Citoyen getCitoyenConnecte() {
        return citoyenConnecte;
    }

    public static void setCitoyenConnecte(Citoyen citoyen) {
        citoyenConnecte=citoyen;
    }
    private static String emailAdministrateurConnecte;

    public static String getEmailAdministrateurConnecte() {
        return emailAdministrateurConnecte;
    }

    public static void setEmailAdministrateurConnecte(String email) {
        emailAdministrateurConnecte = email;
    }
}
