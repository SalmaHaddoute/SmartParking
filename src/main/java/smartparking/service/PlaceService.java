package smartparking.service;

import smartparking.dao.PlaceDAO;
import smartparking.model.Place;
import smartparking.enums.EtatPlace;
import smartparking.util.DataUtils;

import java.sql.SQLException;
import java.util.List;


public class PlaceService {

    private final PlaceDAO placeDAO;

    public PlaceService() {
        this.placeDAO = new PlaceDAO();
    }

    // Ajouter une place
    public void ajouterPlace(Place place) throws SQLException {

        if (place == null) {
            throw new IllegalArgumentException(
                    "La place ne peut pas être null."
            );
        }

        if (place.getNumero() <= 0) {
            throw new IllegalArgumentException(
                    "Le numéro doit être positif."
            );
        }

        if (place.getType() == null) {
            throw new IllegalArgumentException(
                    "Le type de place est obligatoire."
            );
        }

        if (place.getParking() == null ||
                place.getParking().getId() == null) {
            throw new IllegalArgumentException(
                    "Le parking associé est obligatoire."
            );
        }

        // Vérifier que la capacité maximale du parking n'est pas dépassée
        long nbPlacesActuelles = placeDAO.findAll()
                .stream()
                .filter(p -> p.getParking().getId().equals(place.getParking().getId()))
                .count();

        if (place.getParking().getCapacite() > 0
                && nbPlacesActuelles >= place.getParking().getCapacite()) {
            throw new IllegalArgumentException(
                    "Capacité maximale du parking atteinte ("
                            + place.getParking().getCapacite() + " places)."
            );
        }

        placeDAO.save(place);
    }

    // Afficher toutes les places
    public List<Place> afficherPlaces() throws SQLException {
        return placeDAO.findAll();
    }

    // Afficher les places libres
    // Afficher les places libres
    public List<Place> afficherPlacesLibres() throws SQLException {

        return DataUtils.filtrer(
                placeDAO.findAll(),
                p -> p.getEtat() == EtatPlace.LIBRE
        );
    }

    // Modifier une place
    public void modifierPlace(Place place) throws SQLException {

        if (place == null || place.getId() == null) {
            throw new IllegalArgumentException(
                    "Place invalide."
            );
        }

        if (place.getNumero() <= 0) {
            throw new IllegalArgumentException(
                    "Le numéro doit être positif."
            );
        }

        if (place.getType() == null ||
                place.getEtat() == null) {
            throw new IllegalArgumentException(
                    "Le type et l'état sont obligatoires."
            );
        }

        if (place.getParking() == null ||
                place.getParking().getId() == null) {
            throw new IllegalArgumentException(
                    "Le parking associé est obligatoire."
            );
        }

        placeDAO.update(place);
    }

    // Supprimer une place
    public void supprimerPlace(Long id) throws SQLException {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "ID de la place invalide."
            );
        }

        placeDAO.delete(id);
    }
}
