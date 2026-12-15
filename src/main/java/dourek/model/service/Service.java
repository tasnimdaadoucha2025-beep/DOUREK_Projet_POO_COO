package dourek.model.service;

public class Service {

    private final int id;
    private String nom;

    public Service(int id, String nom) {
        this.id = id;
        setNom(nom);
    }

    public int getId() { return id; }
    public String getNom() { return nom; }

    public void setNom(String nom) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom du service est obligatoire !");
        }
        this.nom = nom.trim();
    }

    @Override
    public String toString() {
        return nom;
    }
}