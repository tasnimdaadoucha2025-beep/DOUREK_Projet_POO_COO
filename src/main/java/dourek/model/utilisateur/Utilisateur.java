package dourek.model.utilisateur;

public abstract class Utilisateur {

    private int id;
    private String nom;
    private String email;
    private String motDePasse;

    public Utilisateur(int id, String nom, String email, String motDePasse) {
        setId(id);
        setNom(nom);
        setEmail(email);
        this.motDePasse = motDePasse;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if(id > 0) {
            this.id = id;
        }

    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        if(nom != null && nom.length() > 0) {
            this.nom = nom;
        }

    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email != null && email.contains("@")) {
            this.email = email;
        }
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public void afficherProfil(){
        System.out.println("ID: "+ getId() + "\n Nom : " + getNom() + "\n Email : " + getEmail());
    }
    public boolean seConnecter(String email, String mdp) {
        return this.email != null
                && this.motDePasse != null
                && this.email.equals(email)
                && this.motDePasse.equals(mdp);
    }

}
