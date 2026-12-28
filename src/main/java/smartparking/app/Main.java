package smartparking.app;

import smartparking.model.*;
import smartparking.service.*;
import smartparking.dao.StationnementDAO;
import smartparking.enums.*;
import smartparking.exception.*;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    // Services
    private static final ParkingService parkingService = new ParkingService();
    private static final PlaceService placeService = new PlaceService();
    private static final VehiculeService vehiculeService = new VehiculeService();
    private static final StationnementService stationnementService = new StationnementService();
    private static final StatistiqueService statistiqueService = new StatistiqueService();

    // DAO pour consulter l'historique
    private static final StationnementDAO stationnementDAO = new StationnementDAO();

    public static void main(String[] args) {

        int choix;

        do {
            afficherMenuPrincipal();
            choix = lireEntier("Votre choix : ");

            switch (choix) {
                case 1 -> menuParkings();
                case 2 -> menuPlaces();
                case 3 -> menuVehicules();
                case 4 -> enregistrerEntree();
                case 5 -> enregistrerSortie();
                case 6 -> afficherPlacesDisponibles();
                case 7 -> afficherHistorique();
                case 8 -> afficherStatistiques();
                case 0 -> System.out.println(
                        "Merci d'avoir utilisé SmartParking Connect !");
                default -> System.out.println("Choix invalide.");
            }

        } while (choix != 0);

        scanner.close();
    }

    // =====================================================
    // MENU PRINCIPAL
    // =====================================================

    private static void afficherMenuPrincipal() {

        System.out.println("\n=========== SMARTPARKING CONNECT ===========");
        System.out.println("1. Gestion des parkings");
        System.out.println("2. Gestion des places");
        System.out.println("3. Gestion des véhicules");
        System.out.println("4. Enregistrer une entrée");
        System.out.println("5. Enregistrer une sortie");
        System.out.println("6. Places disponibles");
        System.out.println("7. Historique des stationnements");
        System.out.println("8. Statistiques");
        System.out.println("0. Quitter");
        System.out.println("============================================");
    }

    // =====================================================
    // GESTION DES PARKINGS
    // =====================================================

    private static void menuParkings() {

        int choix;

        do {
            System.out.println("\n===== GESTION DES PARKINGS =====");
            System.out.println("1. Ajouter");
            System.out.println("2. Afficher");
            System.out.println("3. Modifier");
            System.out.println("4. Supprimer");
            System.out.println("0. Retour");

            choix = lireEntier("Votre choix : ");

            switch (choix) {
                case 1 -> ajouterParking();
                case 2 -> afficherParkings();
                case 3 -> modifierParking();
                case 4 -> supprimerParking();
                case 0 -> System.out.println("Retour...");
                default -> System.out.println("Choix invalide.");
            }

        } while (choix != 0);
    }

    private static void ajouterParking() {

        try {
            String nom = lireTexte("Nom : ");
            String adresse = lireTexte("Adresse : ");
            int capacite = lireEntier("Capacité : ");

            Parking parking = new Parking(nom, adresse, capacite);

            parkingService.ajouterParking(parking);

            System.out.println("Parking ajouté. ID : " + parking.getId());

        } catch (SQLException | IllegalArgumentException e) {
            afficherErreur(e);
        }
    }

    private static void afficherParkings() {

        try {
            List<Parking> parkings = parkingService.afficherParkings();

            if (parkings.isEmpty()) {
                System.out.println("Aucun parking.");
                return;
            }

            parkings.forEach(System.out::println);

        } catch (SQLException e) {
            afficherErreur(e);
        }
    }

    private static void modifierParking() {

        try {
            Long id = lireLong("ID du parking : ");

            Optional<Parking> resultat = parkingService.chercherParking(id);

            if (resultat.isEmpty()) {
                System.out.println("Parking introuvable.");
                return;
            }

            Parking parking = resultat.get();

            parking.setNom(lireTexte("Nouveau nom : "));
            parking.setAdresse(lireTexte("Nouvelle adresse : "));
            parking.setCapacite(lireEntier("Nouvelle capacité : "));

            parkingService.modifierParking(parking);

            System.out.println("Parking modifié.");

        } catch (SQLException | IllegalArgumentException e) {
            afficherErreur(e);
        }
    }

    private static void supprimerParking() {

        try {
            Long id = lireLong("ID du parking à supprimer : ");

            parkingService.supprimerParking(id);

            System.out.println("Parking supprimé.");

        } catch (SQLException | IllegalArgumentException e) {
            afficherErreur(e);
        }
    }

    // =====================================================
    // GESTION DES PLACES
    // =====================================================

    private static void menuPlaces() {

        int choix;

        do {
            System.out.println("\n===== GESTION DES PLACES =====");
            System.out.println("1. Ajouter");
            System.out.println("2. Afficher toutes les places");
            System.out.println("3. Modifier");
            System.out.println("4. Supprimer");
            System.out.println("0. Retour");

            choix = lireEntier("Votre choix : ");

            switch (choix) {
                case 1 -> ajouterPlace();
                case 2 -> afficherPlaces();
                case 3 -> modifierPlace();
                case 4 -> supprimerPlace();
                case 0 -> System.out.println("Retour...");
                default -> System.out.println("Choix invalide.");
            }

        } while (choix != 0);
    }

    private static void ajouterPlace() {

        try {
            int numero = lireEntier("Numéro de la place : ");

            System.out.println("Types : STANDARD, ELECTRIQUE, PMR");

            TypePlace type = TypePlace.valueOf(
                    lireTexte("Type : ").toUpperCase()
            );

            Long parkingId = lireLong("ID du parking associé : ");

            Optional<Parking> resultat =
                    parkingService.chercherParking(parkingId);

            if (resultat.isEmpty()) {
                System.out.println("Parking introuvable.");
                return;
            }

            Place place = new Place(numero, type, resultat.get());

            placeService.ajouterPlace(place);

            System.out.println("Place ajoutée.");

        } catch (SQLException | IllegalArgumentException e) {
            afficherErreur(e);
        }
    }

    private static void afficherPlaces() {

        try {
            List<Place> places = placeService.afficherPlaces();

            if (places.isEmpty()) {
                System.out.println("Aucune place.");
                return;
            }

            places.forEach(System.out::println);

        } catch (SQLException e) {
            afficherErreur(e);
        }
    }

    private static void modifierPlace() {

        try {
            Long id = lireLong("ID de la place : ");

            Optional<Place> resultat = placeService.afficherPlaces()
                    .stream()
                    .filter(p -> p.getId().equals(id))
                    .findFirst();

            if (resultat.isEmpty()) {
                System.out.println("Place introuvable.");
                return;
            }

            Place place = resultat.get();

            place.setNumero(lireEntier("Nouveau numéro : "));

            System.out.println("Types : STANDARD, ELECTRIQUE, PMR");

            place.setType(TypePlace.valueOf(
                    lireTexte("Nouveau type : ").toUpperCase()
            ));

            System.out.println("États : LIBRE, OCCUPEE, HORS_SERVICE");

            place.setEtat(EtatPlace.valueOf(
                    lireTexte("Nouvel état : ").toUpperCase()
            ));

            Long parkingId = lireLong("ID du parking : ");

            Optional<Parking> parking =
                    parkingService.chercherParking(parkingId);

            if (parking.isEmpty()) {
                System.out.println("Parking introuvable.");
                return;
            }

            place.setParking(parking.get());

            placeService.modifierPlace(place);

            System.out.println("Place modifiée.");

        } catch (SQLException | IllegalArgumentException e) {
            afficherErreur(e);
        }
    }

    private static void supprimerPlace() {

        try {
            Long id = lireLong("ID de la place à supprimer : ");

            placeService.supprimerPlace(id);

            System.out.println("Place supprimée.");

        } catch (SQLException | IllegalArgumentException e) {
            afficherErreur(e);
        }
    }

    // =====================================================
    // GESTION DES VEHICULES
    // =====================================================

    private static void menuVehicules() {

        int choix;

        do {
            System.out.println("\n===== GESTION DES VEHICULES =====");
            System.out.println("1. Ajouter");
            System.out.println("2. Afficher");
            System.out.println("3. Modifier");
            System.out.println("4. Supprimer");
            System.out.println("0. Retour");

            choix = lireEntier("Votre choix : ");

            switch (choix) {
                case 1 -> ajouterVehicule();
                case 2 -> afficherVehicules();
                case 3 -> modifierVehicule();
                case 4 -> supprimerVehicule();
                case 0 -> System.out.println("Retour...");
                default -> System.out.println("Choix invalide.");
            }

        } while (choix != 0);
    }

    private static void ajouterVehicule() {

        try {
            String immatriculation = lireTexte("Immatriculation : ");
            String proprietaire = lireTexte("Propriétaire : ");

            System.out.println("Types : ELECTRIQUE, NON_ELECTRIQUE");

            TypeVehicule type = TypeVehicule.valueOf(
                    lireTexte("Type : ").toUpperCase()
            );

            boolean autorisationPMR =
                    lireTexte("Autorisation PMR ? (oui/non) ")
                            .equalsIgnoreCase("oui");

            Vehicule vehicule = new Vehicule(
                    immatriculation,
                    proprietaire,
                    type,
                    autorisationPMR
            );

            vehiculeService.ajouterVehicule(vehicule);

            System.out.println("Véhicule ajouté. ID : " + vehicule.getId());

        } catch (SQLException | IllegalArgumentException e) {
            afficherErreur(e);
        }
    }

    private static void afficherVehicules() {

        try {
            List<Vehicule> vehicules = vehiculeService.afficherVehicules();

            if (vehicules.isEmpty()) {
                System.out.println("Aucun véhicule.");
                return;
            }

            vehicules.forEach(System.out::println);

        } catch (SQLException e) {
            afficherErreur(e);
        }
    }

    private static void modifierVehicule() {

        try {
            Long id = lireLong("ID du véhicule : ");

            Optional<Vehicule> resultat =
                    vehiculeService.chercherVehicule(id);

            if (resultat.isEmpty()) {
                System.out.println("Véhicule introuvable.");
                return;
            }

            Vehicule vehicule = resultat.get();

            vehicule.setImmatriculation(
                    lireTexte("Nouvelle immatriculation : ")
            );

            vehicule.setProprietaire(
                    lireTexte("Nouveau propriétaire : ")
            );

            System.out.println("Types : ELECTRIQUE, NON_ELECTRIQUE");

            vehicule.setType(TypeVehicule.valueOf(
                    lireTexte("Nouveau type : ").toUpperCase()
            ));

            vehicule.setAutorisationPMR(
                    lireTexte("Autorisation PMR ? (oui/non) ")
                            .equalsIgnoreCase("oui")
            );

            vehiculeService.modifierVehicule(vehicule);

            System.out.println("Véhicule modifié.");

        } catch (SQLException | IllegalArgumentException e) {
            afficherErreur(e);
        }
    }

    private static void supprimerVehicule() {

        try {
            Long id = lireLong("ID du véhicule à supprimer : ");

            vehiculeService.supprimerVehicule(id);

            System.out.println("Véhicule supprimé.");

        } catch (SQLException | IllegalArgumentException e) {
            afficherErreur(e);
        }
    }

    // =====================================================
    // ENTREE ET SORTIE DES VEHICULES
    // =====================================================

    private static void enregistrerEntree() {

        try {
            Long vehiculeId = lireLong("ID du véhicule : ");
            Long parkingId = lireLong("ID du parking : ");

            stationnementService.entrerVehicule(
                    vehiculeId, parkingId
            );

            System.out.println("Entrée enregistrée avec succès.");

        } catch (VehiculeIntrouvableException |
                 StationnementActifException |
                 PlaceIndisponibleException e) {

            System.out.println("Erreur métier : " + e.getMessage());

        } catch (IllegalArgumentException e) {
            afficherErreur(e);

        } catch (SQLException e) {
            afficherErreurTechnique(e);
        }
    }

    private static void enregistrerSortie() {

        try {
            Long vehiculeId = lireLong("ID du véhicule : ");

            // Récupérer le montant calculé par le service
            double montant =
                    stationnementService.sortirVehicule(vehiculeId);

            System.out.println("\nSortie enregistrée avec succès.");

            // Afficher le montant à payer
            System.out.printf(
                    "Montant à payer : %.2f DH%n",
                    montant
            );

        } catch (StationnementIntrouvableException |
                 OperationInvalideException e) {

            System.out.println("Erreur métier : " + e.getMessage());

        } catch (IllegalArgumentException e) {
            afficherErreur(e);

        } catch (SQLException e) {
            afficherErreurTechnique(e);
        }
    }

    // =====================================================
    // PLACES DISPONIBLES
    // =====================================================

    private static void afficherPlacesDisponibles() {

        try {
            List<Place> places = placeService.afficherPlacesLibres();

            if (places.isEmpty()) {
                System.out.println("Aucune place disponible.");
                return;
            }

            System.out.println("\n===== PLACES DISPONIBLES =====");

            places.forEach(System.out::println);

        } catch (SQLException e) {
            afficherErreur(e);
        }
    }

    // =====================================================
    // HISTORIQUE
    // =====================================================

    private static void afficherHistorique() {

        try {
            List<Stationnement> historique = stationnementDAO.findAll();

            if (historique.isEmpty()) {
                System.out.println("Aucun stationnement enregistré.");
                return;
            }

            System.out.println(
                    "\n===== HISTORIQUE DES STATIONNEMENTS ====="
            );

            historique.forEach(System.out::println);

        } catch (SQLException e) {
            afficherErreur(e);
        }
    }

    // =====================================================
    // STATISTIQUES
    // =====================================================

    private static void afficherStatistiques() {

        int choix;

        do {
            System.out.println("\n===== STATISTIQUES =====");
            System.out.println("1. Taux d'occupation par parking");
            System.out.println("2. Revenu total");
            System.out.println("3. Durée moyenne des stationnements");
            System.out.println("4. Revenus par parking");
            System.out.println("5. Classement des parkings");
            System.out.println("0. Retour");

            choix = lireEntier("Votre choix : ");

            try {
                switch (choix) {

                    case 1 -> {
                        Long id = lireLong("ID du parking : ");

                        double taux =
                                statistiqueService.calculerTauxOccupation(id);

                        System.out.printf(
                                "Taux d'occupation : %.2f %% %n",
                                taux
                        );
                    }

                    case 2 -> {
                        double revenu =
                                statistiqueService.calculerRevenuTotal();

                        System.out.printf(
                                "Revenu total : %.2f DH%n",
                                revenu
                        );
                    }

                    case 3 -> {
                        double duree =
                                statistiqueService.calculerDureeMoyenne();

                        System.out.printf(
                                "Durée moyenne : %.2f heures%n",
                                duree
                        );
                    }

                    case 4 -> {
                        Map<Long, Double> revenus =
                                statistiqueService.calculerRevenuParParking();

                        revenus.forEach((id, montant) ->
                                System.out.println(
                                        "Parking " + id + " : "
                                                + montant + " DH"
                                )
                        );
                    }

                    case 5 -> {
                        List<Parking> classement =
                                statistiqueService.classerParkingsParOccupation();

                        classement.forEach(System.out::println);
                    }

                    case 0 -> System.out.println("Retour...");

                    default -> System.out.println("Choix invalide.");
                }

            } catch (IllegalArgumentException e) {
                afficherErreur(e);

            } catch (SQLException e) {
                afficherErreurTechnique(e);
            }

        } while (choix != 0);
    }

    // =====================================================
    // METHODES UTILITAIRES DE SAISIE
    // =====================================================

    private static String lireTexte(String message) {

        System.out.print(message);
        return scanner.nextLine().trim();
    }

    private static int lireEntier(String message) {

        while (true) {
            try {
                System.out.print(message);

                return Integer.parseInt(
                        scanner.nextLine().trim()
                );

            } catch (NumberFormatException e) {
                System.out.println(
                        "Veuillez saisir un nombre entier."
                );
            }
        }
    }

    private static Long lireLong(String message) {

        while (true) {
            try {
                System.out.print(message);

                return Long.parseLong(
                        scanner.nextLine().trim()
                );

            } catch (NumberFormatException e) {
                System.out.println(
                        "Veuillez saisir un ID valide."
                );
            }
        }
    }

    private static void afficherErreur(Exception e) {

        System.out.println("Erreur : " + e.getMessage());
    }

    private static void afficherErreurTechnique(SQLException e) {

        System.out.println("Erreur technique (base de données) : " + e.getMessage());
    }
}
