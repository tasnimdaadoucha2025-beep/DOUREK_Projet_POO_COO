package dourek.model.guichet;

public class Guichet {

    public record Option(int id, String libelle) {
        @Override
        public String toString() {
            return libelle;
        }
    }

    private final int id;
    private int numero;
    private String nom;
    private int serviceId;
    private int agentId;

    public Guichet(int id, int numero, String nom, int serviceId, int agentId) {
        this.id = id;
        setNumero(numero);
        setNom(nom);
        setServiceId(serviceId);
        setAgentId(agentId);
    }

    public int getId() { return id; }
    public int getNumero() { return numero; }
    public String getNom() { return nom; }
    public int getServiceId() { return serviceId; }
    public int getAgentId() { return agentId; }

    public void setNumero(int numero) {
        if (numero <= 0) {
            throw new IllegalArgumentException("Le numéro doit être positif !");
        }
        this.numero = numero;
    }

    public void setNom(String nom) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom est obligatoire !");
        }
        this.nom = nom.trim();
    }

    public void setServiceId(int serviceId) {
        if (serviceId <= 0) {
            throw new IllegalArgumentException("Choisissez un service !");
        }
        this.serviceId = serviceId;
    }

    public void setAgentId(int agentId) {
        if (agentId <= 0) {
            throw new IllegalArgumentException("Choisissez un agent !");
        }
        this.agentId = agentId;
    }
}