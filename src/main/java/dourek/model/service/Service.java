package dourek.model.service;

import dourek.model.fileattente.*;
import dourek.model.statistique.*;


import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


public abstract class Service implements Statistiquable {

    private String nom;
    private int dureeMoyenne;                       
    private final FileAttente file;
    private final List<Guichet> guichets = new ArrayList<>();
    private final List<CreneauRendezVous> creneaux = new ArrayList<>();

    protected Service(String nom, int dureeMoyenne) {
        setNom(nom);
        setDureeMoyenne(dureeMoyenne);
        this.file = new FileAttente();
    }

    public abstract int estimerDureeTraitement();

    public void ajouterGuichet(Guichet g) {
        if (g == null) throw new IllegalArgumentException("Le guichet ne peut pas être null.");
        for (Guichet existant : guichets) {
            if (existant.getNumero() == g.getNumero())
                throw new IllegalArgumentException("Le guichet n°" + g.getNumero() + " existe déjà dans ce service.");
        }
        guichets.add(g);
    }

     
    public boolean verifierDisponibilite(Citoyen c) {
        if (getNombreGuichetsOuverts() == 0) return false;
        if (c != null) {
            for (Ticket t : c.getTicketsActifs()) {
                if (t.getService() == this && t.estActif()) return false;
            }
        }
        return true;
    }

    public int getNombreGuichetsOuverts() {
        int n = 0;
        for (Guichet g : guichets) if (g.isOuvert()) n++;
        return n;
    }

    @Override
    public Map<String, Double> genererIndicateurs() {
        Map<String, Double> m = new LinkedHashMap<>();
        m.put("dureeMoyenne", (double) dureeMoyenne);
        m.put("dureeEstimee", (double) estimerDureeTraitement());
        m.put("nbGuichets", (double) guichets.size());
        m.put("nbGuichetsOuverts", (double) getNombreGuichetsOuverts());
        m.put("ticketsEnAttente", (double) file.taille());
        return m;
    }

    // ---- getters / setters ----
    public String getNom() { return nom; }
    public void setNom(String nom) {
        if (nom == null || nom.isBlank()) throw new IllegalArgumentException("Le nom du service est obligatoire.");
        this.nom = nom.trim();
    }
    public int getDureeMoyenne() { return dureeMoyenne; }
    public void setDureeMoyenne(int dureeMoyenne) {
        if (dureeMoyenne <= 0) throw new IllegalArgumentException("La durée moyenne doit être > 0.");
        this.dureeMoyenne = dureeMoyenne;
    }
    public FileAttente getFile() { return file; }
    public List<Guichet> getGuichets() { return new ArrayList<>(guichets); }
    public List<CreneauRendezVous> getCreneaux() { return creneaux; }

    @Override
    public String toString() { return nom; }
}
