
package smartparking.service;

import smartparking.dao.ParkingDAO;
import smartparking.model.Parking;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ParkingService {

    // DAO pour communiquer avec la base de données
    private final ParkingDAO parkingDAO;

    // Constructeur
    public ParkingService() {
        this.parkingDAO = new ParkingDAO();
    }

    // Ajouter un parking
    public void ajouterParking(Parking parking) throws SQLException {

        if (parking == null) {
            throw new IllegalArgumentException(
                    "Le parking ne peut pas être null."
            );
        }

        // Vérifier le nom
        if (parking.getNom() == null ||
                parking.getNom().isBlank()) {

            throw new IllegalArgumentException(
                    "Le nom du parking est obligatoire."
            );
        }

        // Vérifier l'adresse
        if (parking.getAdresse() == null ||
                parking.getAdresse().isBlank()) {

            throw new IllegalArgumentException(
                    "L'adresse du parking est obligatoire."
            );
        }

        // Vérifier la capacité
        if (parking.getCapacite() <= 0) {
            throw new IllegalArgumentException(
                    "La capacité doit être positive."
            );
        }

        // Enregistrer dans la base de données
        parkingDAO.save(parking);
    }

    // Rechercher un parking
    public Optional<Parking> chercherParking(Long id)
            throws SQLException {

        return parkingDAO.findById(id);
    }

    // Afficher tous les parkings
    public List<Parking> afficherParkings()
            throws SQLException {

        return parkingDAO.findAll();
    }

    // Modifier un parking
    public void modifierParking(Parking parking)
            throws SQLException {

        if (parking == null || parking.getId() == null) {
            throw new IllegalArgumentException(
                    "Parking invalide."
            );
        }

        if (parking.getNom() == null ||
                parking.getNom().isBlank()) {

            throw new IllegalArgumentException(
                    "Le nom du parking est obligatoire."
            );
        }

        if (parking.getAdresse() == null ||
                parking.getAdresse().isBlank()) {

            throw new IllegalArgumentException(
                    "L'adresse du parking est obligatoire."
            );
        }

        if (parking.getCapacite() <= 0) {
            throw new IllegalArgumentException(
                    "La capacité doit être positive."
            );
        }

        parkingDAO.update(parking);
    }

    // Supprimer un parking
    public void supprimerParking(Long id)
            throws SQLException {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "ID du parking invalide."
            );
        }

        parkingDAO.delete(id);
    }
}
