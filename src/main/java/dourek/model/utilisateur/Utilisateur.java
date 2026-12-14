package dourek.model.utilisateur;

public abstract class Utilisateur {

    private int id;
    private String nom;
    private String prenom;
    private String email;
    private String motDePasse;

    public Utilisateur(int id, String nom, String prenom,
                       String email, String motDePasse) {

        setId(id);
        setNom(nom);
        setPrenom(prenom);
        setEmail(email);
        setMotDePasse(motDePasse);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id > 0) {
            this.id = id;
        }
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        if (nom != null && !nom.trim().isEmpty()) {
            this.nom = nom;
        }
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        if (prenom != null && !prenom.trim().isEmpty()) {
            this.prenom = prenom;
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

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        if (motDePasse != null && !motDePasse.trim().isEmpty()) {
            this.motDePasse = motDePasse;
        }
    }

    public void afficherProfil() {
        System.out.println(
                "ID : " + getId()
                        + "\nNom : " + getNom()
                        + "\nPrénom : " + getPrenom()
                        + "\nEmail : " + getEmail()
        );
    }

    public boolean seConnecter(String email, String mdp) {
        return this.email != null
                && this.motDePasse != null
                && this.email.equals(email)
                && this.motDePasse.equals(mdp);
    }
}
