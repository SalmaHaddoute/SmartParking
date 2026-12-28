package smartparking.socket;

import smartparking.service.PlaceService;
import smartparking.model.Place;
import java.util.List;
import java.sql.SQLException;
import smartparking.service.StationnementService;
import smartparking.dao.VehiculeDAO;
import smartparking.model.Vehicule;
import java.util.Optional;
import smartparking.exception.*;

import java.io.*;
import java.net.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ParkingServer {

    private static final int PORT = 5000;

    private static final PlaceService placeService = new PlaceService();

    private static final StationnementService stationnementService =
            new StationnementService();

    private static final VehiculeDAO vehiculeDAO = new VehiculeDAO();

    public static void main(String[] args) {

        ExecutorService pool = Executors.newFixedThreadPool(10);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            System.out.println("Serveur SmartParking démarré...");
            System.out.println("En attente des clients sur le port " + PORT);

            while (true) {

                Socket clientSocket = serverSocket.accept();

                System.out.println(
                        "Nouveau client connecté : "
                                + clientSocket.getInetAddress()
                );

                pool.execute(() -> {
                    try {
                        traiterClient(clientSocket);
                    } catch (IOException e) {
                        System.out.println("Erreur client : " + e.getMessage());
                    }
                });
            }

        } catch (IOException e) {
            System.out.println("Erreur serveur : " + e.getMessage());
        }
        finally {
            pool.shutdown();
            System.out.println("Pool de Threads arrêté.");
        }
    }

    // Traiter la communication avec un client
    private static void traiterClient(Socket clientSocket)
            throws IOException {

        try (
                BufferedReader in = new BufferedReader(
                        new InputStreamReader(clientSocket.getInputStream())
                );

                PrintWriter out = new PrintWriter(
                        clientSocket.getOutputStream(), true
                )
        ) {

            String commande = in.readLine();

            System.out.println("Commande reçue : " + commande);

            if ("LIST_PLACES".equalsIgnoreCase(commande)) {

                try {
                    out.println(listerPlaces());
                } catch (SQLException e) {
                    out.println("ERROR : Impossible de récupérer les places.");
                }

            } else if (commande != null &&
                    commande.trim().toUpperCase().startsWith("ENTER ")) {

                out.println(traiterEntree(commande));

            } else if (commande != null &&
                    commande.trim().toUpperCase().startsWith("EXIT ")) {

                out.println(traiterSortie(commande));

            } else {

                out.println("ERROR : Commande inconnue.");
            }
        }
    }
    private static String listerPlaces() throws SQLException {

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
    private static String traiterEntree(String commande) {

        String[] parties = commande.trim().split("\\s+");

        // Vérifier le format de la commande
        if (parties.length != 3) {
            return "ERROR : Format attendu : ENTER <immatriculation> <parkingId>";
        }

        try {

            String immatriculation = parties[1];
            Long parkingId = Long.parseLong(parties[2]);

            // Rechercher le véhicule
            Optional<Vehicule> vehiculeOpt =
                    vehiculeDAO.findByImmatriculation(immatriculation);

            if (vehiculeOpt.isEmpty()) {
                return "ERROR : Véhicule introuvable.";
            }

            Vehicule vehicule = vehiculeOpt.get();

            // Enregistrer l'entrée du véhicule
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
    private static String traiterSortie(String commande) {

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