package smartparking.service;

// DAO
import smartparking.dao.ParkingDAO;
import smartparking.dao.PlaceDAO;
import smartparking.dao.StationnementDAO;

// Modèles
import smartparking.model.Parking;
import smartparking.model.Place;
import smartparking.model.Stationnement;

// Enums
import smartparking.enums.EtatPlace;
import smartparking.enums.StatutStationnement;

// Java
import java.sql.SQLException;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Comparator;
import java.util.stream.Collectors;

public class StatistiqueService {

    // DAO utilisés
    private final ParkingDAO parkingDAO;
    private final PlaceDAO placeDAO;
    private final StationnementDAO stationnementDAO;

    // Constructeur
    public StatistiqueService() {
        this.parkingDAO = new ParkingDAO();
        this.placeDAO = new PlaceDAO();
        this.stationnementDAO = new StationnementDAO();
    }

    // 1. Calculer le taux d'occupation d'un parking
    public double calculerTauxOccupation(Long parkingId)
            throws SQLException {

        // Vérifier que le parking existe
        parkingDAO.findById(parkingId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Parking introuvable.")
                );

        // Récupérer les places du parking
        List<Place> places = placeDAO.findAll()
                .stream()
                .filter(p -> p.getParking().getId().equals(parkingId))
                .toList();

        if (places.isEmpty()) {
            return 0.0;
        }

        // Compter les places occupées
        long nbOccupees = places.stream()
                .filter(p -> p.getEtat() == EtatPlace.OCCUPEE)
                .count();

        // Calculer le pourcentage
        return (double) nbOccupees / places.size() * 100;
    }

    // 2. Calculer le revenu total
    public double calculerRevenuTotal() throws SQLException {

        return stationnementDAO.findAll()
                .stream()
                .filter(s -> s.getStatut() == StatutStationnement.TERMINE)
                .mapToDouble(Stationnement::getMontant)
                .sum();
    }

    // 3. Calculer la durée moyenne des stationnements en heures
    public double calculerDureeMoyenne() throws SQLException {

        return stationnementDAO.findAll()
                .stream()
                .filter(s -> s.getStatut() == StatutStationnement.TERMINE)
                .filter(s -> s.getDateSortie() != null)
                .mapToLong(s -> Duration.between(
                        s.getDateEntree(),
                        s.getDateSortie()
                ).toMinutes())
                .average()
                .orElse(0.0) / 60.0;
    }

    // 4. Calculer le revenu de chaque parking
    public Map<Long, Double> calculerRevenuParParking()
            throws SQLException {

        return stationnementDAO.findAll()
                .stream()
                .filter(s -> s.getStatut() == StatutStationnement.TERMINE)
                .collect(Collectors.groupingBy(
                        s -> s.getPlace().getParking().getId(),
                        Collectors.summingDouble(Stationnement::getMontant)
                ));
    }

    // 5. Classer les parkings par taux d'occupation décroissant
    public List<Parking> classerParkingsParOccupation()
            throws SQLException {

        // Récupérer les parkings et toutes leurs places
        List<Parking> parkings = parkingDAO.findAll();
        List<Place> toutesPlaces = placeDAO.findAll();

        // Regrouper les places par parking
        Map<Long, List<Place>> placesParParking = toutesPlaces.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getParking().getId()
                ));

        // Calculer le taux de chaque parking
        Map<Long, Double> tauxParParking = new HashMap<>();

        for (Parking parking : parkings) {

            List<Place> places = placesParParking.getOrDefault(
                    parking.getId(),
                    List.of()
            );

            long nbOccupees = places.stream()
                    .filter(p -> p.getEtat() == EtatPlace.OCCUPEE)
                    .count();

            double taux = places.isEmpty()
                    ? 0.0
                    : (double) nbOccupees / places.size() * 100;

            tauxParParking.put(parking.getId(), taux);
        }

        // Trier les parkings du plus occupé au moins occupé
        return parkings.stream()
                .sorted(
                        Comparator.comparingDouble(
                                (Parking p) -> tauxParParking.get(p.getId())
                        ).reversed()
                )
                .toList();
    }
}
