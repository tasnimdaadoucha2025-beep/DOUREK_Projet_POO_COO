package dourek.model.service;

public class ServiceAdministratif extends Service {

    private String typeDocument;

    public ServiceAdministratif(String nom, int dureeMoyenne, String typeDocument) {
        super(nom, dureeMoyenne);
        setTypeDocument(typeDocument);
    }

    @Override
    public int estimerDureeTraitement() {
        int ouverts = Math.max(1, getNombreGuichetsOuverts());
        int enAttente = getFile().taille();
        return (int) Math.ceil(getDureeMoyenne() * (1.0 + (double) enAttente / ouverts));
    }

    public String getTypeDocument() { return typeDocument; }
    public void setTypeDocument(String typeDocument) {
        if (typeDocument == null || typeDocument.isBlank())
            throw new IllegalArgumentException("Le type de document est obligatoire.");
        this.typeDocument = typeDocument.trim();
    }
}
