package smartparking.service;

import smartparking.dao.VehiculeDAO;
import smartparking.model.Vehicule;
import smartparking.enums.TypeVehicule;
import smartparking.util.DataUtils;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class VehiculeService {

    private final VehiculeDAO vehiculeDAO;

    // Constructeur
    public VehiculeService() {
        this.vehiculeDAO = new VehiculeDAO();
    }

    // Ajouter un véhicule
    public void ajouterVehicule(Vehicule vehicule)
            throws SQLException {

        if (vehicule == null) {
            throw new IllegalArgumentException(
                    "Le véhicule ne peut pas être null."
            );
        }

        if (vehicule.getImmatriculation() == null ||
                vehicule.getImmatriculation().isBlank()) {

            throw new IllegalArgumentException(
                    "L'immatriculation est obligatoire."
            );
        }

        if (vehicule.getProprietaire() == null ||
                vehicule.getProprietaire().isBlank()) {

            throw new IllegalArgumentException(
                    "Le propriétaire est obligatoire."
            );
        }

        if (vehicule.getType() == null) {
            throw new IllegalArgumentException(
                    "Le type du véhicule est obligatoire."
            );
        }

        vehiculeDAO.save(vehicule);
    }

    // Rechercher un véhicule par ID
    public Optional<Vehicule> chercherVehicule(Long id)
            throws SQLException {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "ID du véhicule invalide."
            );
        }

        return vehiculeDAO.findById(id);
    }

    // Afficher tous les véhicules
    public List<Vehicule> afficherVehicules()
            throws SQLException {

        return vehiculeDAO.findAll();
    }

    // Afficher les véhicules électriques
    public List<Vehicule> afficherVehiculesElectriques()
            throws SQLException {

        return DataUtils.filtrer(
                vehiculeDAO.findAll(),
                v -> v.getType() == TypeVehicule.ELECTRIQUE
        );
    }

    // Modifier un véhicule
    public void modifierVehicule(Vehicule vehicule)
            throws SQLException {

        if (vehicule == null || vehicule.getId() == null) {
            throw new IllegalArgumentException(
                    "Véhicule invalide."
            );
        }

        if (vehicule.getImmatriculation() == null ||
                vehicule.getImmatriculation().isBlank()) {

            throw new IllegalArgumentException(
                    "L'immatriculation est obligatoire."
            );
        }

        if (vehicule.getProprietaire() == null ||
                vehicule.getProprietaire().isBlank()) {

            throw new IllegalArgumentException(
                    "Le propriétaire est obligatoire."
            );
        }

        if (vehicule.getType() == null) {
            throw new IllegalArgumentException(
                    "Le type du véhicule est obligatoire."
            );
        }

        vehiculeDAO.update(vehicule);
    }

    // Supprimer un véhicule
    public void supprimerVehicule(Long id)
            throws SQLException {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "ID du véhicule invalide."
            );
        }

        vehiculeDAO.delete(id);
    }
}
