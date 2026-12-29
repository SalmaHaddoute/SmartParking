
package smartparking.socket;

import smartparking.service.PlaceService;
import smartparking.service.StationnementService;
import smartparking.dao.VehiculeDAO;
import smartparking.model.Place;
import smartparking.model.Vehicule;
import smartparking.exception.*;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ParkingCommandHandler {

    private final PlaceService placeService = new PlaceService();
    private final StationnementService stationnementService =
            new StationnementService();
    private final VehiculeDAO vehiculeDAO = new VehiculeDAO();

    // Distribuer les commandes selon leur type
    public String traiterCommande(String commande) {

        if (commande == null || commande.trim().isEmpty()) {
            return "ERROR : Commande vide.";
        }

        String commandeNettoyee = commande.trim();

        if ("LIST_PLACES".equalsIgnoreCase(commandeNettoyee)) {
            try {
                return listerPlaces();
            } catch (SQLException e) {
                return "ERROR : Impossible de récupérer les places.";
            }

        } else if (commandeNettoyee.toUpperCase().startsWith("ENTER ")) {
            return traiterEntree(commandeNettoyee);

        } else if (commandeNettoyee.toUpperCase().startsWith("EXIT ")) {
            return traiterSortie(commandeNettoyee);

        } else {
            return "ERROR : Commande inconnue.";
        }
    }

    // Lister les places disponibles dans le système
    private String listerPlaces() throws SQLException {

        List<Place> places = placeService.afficherPlaces();

        StringBuilder resultat = new StringBuilder();

        for (Place place : places) {
            resultat.append("Place ")
                    .append(place.getNumero())
                    .append(" | Type : ")
                    .append(place.getType())
                    .append(" | Etat : ")
                    .append(place.getEtat())
                    .append("\n");
        }

        return resultat.toString();
    }

    // Traiter l'entrée d'un véhicule
    private String traiterEntree(String commande) {

        String[] parties = commande.trim().split("\\s+");

        if (parties.length != 3) {
            return "ERROR : Format attendu : ENTER <immatriculation> <parkingId>";
        }

        try {
            String immatriculation = parties[1];
            Long parkingId = Long.parseLong(parties[2]);

            Optional<Vehicule> vehiculeOpt =
                    vehiculeDAO.findByImmatriculation(immatriculation);

            if (vehiculeOpt.isEmpty()) {
                return "ERROR : Véhicule introuvable.";
            }

            Vehicule vehicule = vehiculeOpt.get();

            stationnementService.entrerVehiculeSecurise(
                    vehicule.getId(),
                    parkingId
            );

            return "SUCCESS : Entrée enregistrée pour le véhicule "
                    + immatriculation;

        } catch (NumberFormatException e) {
            return "ERROR : L'identifiant du parking doit être un nombre.";

        } catch (VehiculeIntrouvableException e) {
            return "ERROR : " + e.getMessage();

        } catch (StationnementActifException e) {
            return "ERROR : " + e.getMessage();

        } catch (PlaceIndisponibleException e) {
            return "ERROR : " + e.getMessage();

        } catch (SQLException e) {
            return "ERROR : Problème d'accès à la base de données.";

        } catch (IllegalArgumentException e) {
            return "ERROR : " + e.getMessage();
        }
    }

    // Traiter la sortie d'un véhicule
    private String traiterSortie(String commande) {

        String[] parties = commande.trim().split("\\s+");

        if (parties.length != 2) {
            return "ERROR : Format attendu : EXIT <immatriculation>";
        }

        try {
            String immatriculation = parties[1];

            Optional<Vehicule> vehiculeOpt =
                    vehiculeDAO.findByImmatriculation(immatriculation);

            if (vehiculeOpt.isEmpty()) {
                return "ERROR : Véhicule introuvable.";
            }

            Vehicule vehicule = vehiculeOpt.get();

            double montant = stationnementService.sortirVehicule(
                    vehicule.getId()
            );

            return "SUCCESS : Sortie enregistrée pour "
                    + immatriculation
                    + " | Montant à payer : "
                    + montant + " DH";

        } catch (StationnementIntrouvableException e) {
            return "ERROR : " + e.getMessage();

        } catch (OperationInvalideException e) {
            return "ERROR : " + e.getMessage();

        } catch (SQLException e) {
            return "ERROR : Problème d'accès à la base de données.";
        }
    }
}
