
package smartparking.model;

import smartparking.enums.TypePlace;
import smartparking.enums.EtatPlace;

public class Place {

    // Les attributs
    private Long id;
    private int numero;
    private TypePlace type;
    private EtatPlace etat;
    private Parking parking;

    // Constructeur
    public Place(Long id, int numero, TypePlace type,
                 EtatPlace etat, Parking parking) {

        this.id = id;
        this.numero = numero;
        this.type = type;
        this.etat = etat;
        this.parking = parking;
    }

    // Constructeur sans ID
    public Place(int numero, TypePlace type,
                 Parking parking) {

        this.numero = numero;
        this.type = type;
        this.etat = EtatPlace.LIBRE;
        this.parking = parking;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public TypePlace getType() {
        return type;
    }

    public void setType(TypePlace type) {
        this.type = type;
    }

    public EtatPlace getEtat() {
        return etat;
    }

    public void setEtat(EtatPlace etat) {
        this.etat = etat;
    }

    public Parking getParking() {
        return parking;
    }

    public void setParking(Parking parking) {
        this.parking = parking;
    }

    // Affichage des informations
    @Override
    public String toString() {
        return "Place{" +
                "id=" + id +
                ", numero=" + numero +
                ", type=" + type +
                ", etat=" + etat +
                '}';
    }
}
