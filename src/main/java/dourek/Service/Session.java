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
}
