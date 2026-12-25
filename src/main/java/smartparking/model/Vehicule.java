
package smartparking.model;

import smartparking.enums.TypeVehicule;

public class Vehicule {

    // Les attributs
    private Long id;
    private String immatriculation;
    private String proprietaire;
    private TypeVehicule type;
    private boolean autorisationPMR;

    // Constructeur
    public Vehicule(Long id, String immatriculation,
                    String proprietaire, TypeVehicule type,
                    boolean autorisationPMR) {

        this.id = id;
        this.immatriculation = immatriculation;
        this.proprietaire = proprietaire;
        this.type = type;
        this.autorisationPMR = autorisationPMR;
    }

    // Constructeur sans ID
    public Vehicule(String immatriculation,
                    String proprietaire, TypeVehicule type,
                    boolean autorisationPMR) {

        this.immatriculation = immatriculation;
        this.proprietaire = proprietaire;
        this.type = type;
        this.autorisationPMR = autorisationPMR;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getImmatriculation() {
        return immatriculation;
    }

    public void setImmatriculation(String immatriculation) {
        this.immatriculation = immatriculation;
    }

    public String getProprietaire() {
        return proprietaire;
    }

    public void setProprietaire(String proprietaire) {
        this.proprietaire = proprietaire;
    }

    public TypeVehicule getType() {
        return type;
    }

    public void setType(TypeVehicule type) {
        this.type = type;
    }

    public boolean isAutorisationPMR() {
        return autorisationPMR;
    }

    public void setAutorisationPMR(boolean autorisationPMR) {
        this.autorisationPMR = autorisationPMR;
    }

    // Affichage des informations
    @Override
    public String toString() {
        return "Vehicule{" +
                "id=" + id +
                ", immatriculation='" + immatriculation + '\'' +
                ", proprietaire='" + proprietaire + '\'' +
                ", type=" + type +
                ", autorisationPMR=" + autorisationPMR +
                '}';
    }
}
