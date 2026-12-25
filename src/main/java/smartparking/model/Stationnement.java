
package smartparking.model;

import java.time.LocalDateTime;
import smartparking.enums.StatutStationnement;

public class Stationnement {

    // Les attributs
    private Long id;
    private LocalDateTime dateEntree;
    private LocalDateTime dateSortie;
    private double montant;
    private Vehicule vehicule;
    private Place place;
    private StatutStationnement statut;

    // Constructeur
    public Stationnement(Long id, LocalDateTime dateEntree,
                         LocalDateTime dateSortie, double montant,
                         Vehicule vehicule, Place place,
                         StatutStationnement statut) {

        this.id = id;
        this.dateEntree = dateEntree;
        this.dateSortie = dateSortie;
        this.montant = montant;
        this.vehicule = vehicule;
        this.place = place;
        this.statut = statut;
    }

    // Constructeur sans ID
    public Stationnement(Vehicule vehicule, Place place) {

        this.vehicule = vehicule;
        this.place = place;
        this.dateEntree = LocalDateTime.now();
        this.dateSortie = null;
        this.montant = 0;
        this.statut = StatutStationnement.ACTIF;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getDateEntree() {
        return dateEntree;
    }

    public void setDateEntree(LocalDateTime dateEntree) {
        this.dateEntree = dateEntree;
    }

    public LocalDateTime getDateSortie() {
        return dateSortie;
    }

    public void setDateSortie(LocalDateTime dateSortie) {
        this.dateSortie = dateSortie;
    }

    public double getMontant() {
        return montant;
    }

    public void setMontant(double montant) {
        this.montant = montant;
    }

    public Vehicule getVehicule() {
        return vehicule;
    }

    public void setVehicule(Vehicule vehicule) {
        this.vehicule = vehicule;
    }

    public Place getPlace() {
        return place;
    }

    public void setPlace(Place place) {
        this.place = place;
    }

    public StatutStationnement getStatut() {
        return statut;
    }

    public void setStatut(StatutStationnement statut) {
        this.statut = statut;
    }

    // Affichage des informations
    @Override
    public String toString() {
        return "Stationnement{" +
                "id=" + id +
                ", dateEntree=" + dateEntree +
                ", dateSortie=" + dateSortie +
                ", montant=" + montant +
                ", statut=" + statut +
                '}';
    }
}
