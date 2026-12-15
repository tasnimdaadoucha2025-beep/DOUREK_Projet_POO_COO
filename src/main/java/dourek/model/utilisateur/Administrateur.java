package dourek.model.utilisateur;

public class Administrateur extends Utilisateur {

    public Administrateur(int id, String nom, String prenom,
                          String email, String motDePasse) {
        super(id, nom, prenom, email, motDePasse);
    }

    @Override
    public void afficherProfil() {
        super.afficherProfil();
        System.out.println("Rôle : ADMINISTRATEUR");
    }
}
