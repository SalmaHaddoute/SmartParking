package smartparking.service;

import smartparking.dao.*;
import smartparking.model.*;
import smartparking.enums.*;
import smartparking.exception.*;
import smartparking.util.DatabaseConnection;
import smartparking.util.DataUtils;

import java.sql.*;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

public class StationnementService {

    private final VehiculeDAO vehiculeDAO;
    private final PlaceDAO placeDAO;
    private final StationnementDAO stationnementDAO;

    // Constructeur
    public StationnementService() {
        this.vehiculeDAO = new VehiculeDAO();
        this.placeDAO = new PlaceDAO();
        this.stationnementDAO = new StationnementDAO();
    }

    // Vérifier si une place est compatible avec un véhicule
    private boolean estCompatible(Vehicule vehicule, Place place) {

        // Vérifier si la place est libre
        if (place.getEtat() != EtatPlace.LIBRE) {
            return false;
        }

        // Une place PMR nécessite une autorisation PMR
        if (place.getType() == TypePlace.PMR) {
            return vehicule.isAutorisationPMR();
        }

        // Véhicule électrique
        if (vehicule.getType() == TypeVehicule.ELECTRIQUE) {
            return place.getType() == TypePlace.STANDARD
                    || place.getType() == TypePlace.ELECTRIQUE;
        }

        // Véhicule non électrique
        return place.getType() == TypePlace.STANDARD;
    }

    // Règle de priorité entre plusieurs places compatibles (plus petite valeur = plus prioritaire)
    // 1. PMR pour un véhicule avec autorisation PMR
    // 2. ELECTRIQUE pour un véhicule électrique
    // 3. STANDARD par défaut
    private int prioritePlace(Vehicule vehicule, Place place) {

        if (vehicule.isAutorisationPMR() && place.getType() == TypePlace.PMR) {
            return 1;
        }

        if (vehicule.getType() == TypeVehicule.ELECTRIQUE
                && place.getType() == TypePlace.ELECTRIQUE) {
            return 2;
        }

        return 3;
    }

    // Enregistrer l'entrée d'un véhicule
    public void entrerVehicule(Long vehiculeId, Long parkingId)
            throws SQLException,
            VehiculeIntrouvableException,
            StationnementActifException,
            PlaceIndisponibleException {

        // Vérifier les IDs
        if (vehiculeId == null || vehiculeId <= 0 ||
                parkingId == null || parkingId <= 0) {
            throw new IllegalArgumentException("ID invalide.");
        }

        // 1. Rechercher le véhicule
        Vehicule vehicule = vehiculeDAO.findById(vehiculeId)
                .orElseThrow(() ->
                        new VehiculeIntrouvableException(
                                "Véhicule introuvable."
                        )
                );

        // 2. Ouvrir une connexion
        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                // 3. Vérifier si le véhicule possède déjà
                // un stationnement actif
                boolean dejaActif =
                        stationnementDAO.existeStationnementActif(
                                conn, vehiculeId
                        );

                if (dejaActif) {
                    throw new StationnementActifException(
                            "Ce véhicule possède déjà un stationnement actif."
                    );
                }

                // 4. Récupérer les places du parking choisi
                List<Place> places =
                        placeDAO.findAllByParkingId(conn, parkingId);

                // 5. Chercher la meilleure place compatible selon la règle de priorité
                Place place = places.stream()
                        .filter(p -> p.getEtat() == EtatPlace.LIBRE)
                        .filter(p -> estCompatible(vehicule, p))
                        .min(Comparator
                                .comparingInt((Place p) -> prioritePlace(vehicule, p))
                                .thenComparingInt(Place::getNumero))
                        .orElseThrow(() ->
                                new PlaceIndisponibleException(
                                        "Aucune place compatible disponible."
                                )
                        );

                // 6. Créer un nouveau stationnement
                Stationnement stationnement =
                        new Stationnement(vehicule, place);

                // 7. Enregistrer le stationnement
                stationnementDAO.save(conn, stationnement);

                // 8. Changer l'état de la place
                placeDAO.updateEtat(
                        conn,
                        place.getId(),
                        EtatPlace.OCCUPEE
                );

                // 9. Valider la transaction
                conn.commit();

            } catch (Exception e) {

                // Annuler les opérations en cas d'erreur
                try {
                    conn.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }

                if (e instanceof SQLException ex) throw ex;
                if (e instanceof StationnementActifException ex) throw ex;
                if (e instanceof PlaceIndisponibleException ex) throw ex;

                throw new SQLException(e);
            }
        }
    }
    // Enregistrer l'entrée d'un véhicule avec verrouillage SQL
    public void entrerVehiculeSecurise(Long vehiculeId, Long parkingId)
            throws SQLException,
            VehiculeIntrouvableException,
            StationnementActifException,
            PlaceIndisponibleException {

        if (vehiculeId == null || vehiculeId <= 0 ||
                parkingId == null || parkingId <= 0) {
            throw new IllegalArgumentException("ID invalide.");
        }

        Vehicule vehicule = vehiculeDAO.findById(vehiculeId)
                .orElseThrow(() ->
                        new VehiculeIntrouvableException("Véhicule introuvable.")
                );

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                boolean dejaActif =
                        stationnementDAO.existeStationnementActif(conn, vehiculeId);

                if (dejaActif) {
                    throw new StationnementActifException(
                            "Ce véhicule possède déjà un stationnement actif."
                    );
                }

                // Récupérer les places libres avec verrouillage SQL
                List<Place> places =
                        placeDAO.findAllByParkingIdForUpdate(conn, parkingId);

                // Chercher la meilleure place compatible
                Place place = places.stream()
                        .filter(p -> estCompatible(vehicule, p))
                        .min(Comparator
                                .comparingInt((Place p) ->
                                        prioritePlace(vehicule, p))
                                .thenComparingInt(Place::getNumero))
                        .orElseThrow(() ->
                                new PlaceIndisponibleException(
                                        "Aucune place compatible disponible."
                                )
                        );

                Stationnement stationnement =
                        new Stationnement(vehicule, place);

                stationnementDAO.save(conn, stationnement);

                placeDAO.updateEtat(
                        conn,
                        place.getId(),
                        EtatPlace.OCCUPEE
                );

                conn.commit();

            } catch (Exception e) {

                try {
                    conn.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }

                if (e instanceof SQLException ex) throw ex;
                if (e instanceof StationnementActifException ex) throw ex;
                if (e instanceof PlaceIndisponibleException ex) throw ex;

                throw new SQLException(e);
            }
        }
    }

    // Enregistrer la sortie d'un véhicule
    // La méthode retourne le montant à payer
    public double sortirVehicule(Long vehiculeId)
            throws SQLException,
            StationnementIntrouvableException,
            OperationInvalideException {

        // Vérifier l'ID
        if (vehiculeId == null || vehiculeId <= 0) {
            throw new IllegalArgumentException(
                    "ID du véhicule invalide."
            );
        }

        // 1. Ouvrir une connexion
        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {

                // 2. Rechercher le stationnement actif du véhicule
                Stationnement s =
                        stationnementDAO.findActiveByVehicule(
                                conn, vehiculeId
                        ).orElseThrow(() ->
                                new StationnementIntrouvableException(
                                        "Aucun stationnement actif pour ce véhicule."
                                )
                        );

                // 3. Enregistrer la date de sortie
                LocalDateTime dateSortie = LocalDateTime.now();

                // Vérifier la date d'entrée
                if (s.getDateEntree() == null ||
                        !dateSortie.isAfter(s.getDateEntree())) {

                    throw new OperationInvalideException(
                            "La date de sortie doit être après la date d'entrée."
                    );
                }

                // 4. Calculer la durée
                Duration duree = Duration.between(
                        s.getDateEntree(),
                        dateSortie
                );

                long secondes = duree.getSeconds();

                // 5. Calculer les heures commencées
                // Toute heure commencée est facturée
                long heures = secondes / 3600;

                if (secondes % 3600 != 0 || duree.getNano() > 0) {
                    heures++;
                }

                // Minimum une heure
                heures = Math.max(1, heures);

                // 6. Calculer le montant
                double montant = heures * 5.0;

                // 7. Modifier les informations du stationnement
                s.setDateSortie(dateSortie);
                s.setMontant(montant);
                s.setStatut(StatutStationnement.TERMINE);

                // 8. Enregistrer les modifications
                stationnementDAO.update(conn, s);

                // 9. Libérer la place
                placeDAO.updateEtat(
                        conn,
                        s.getPlace().getId(),
                        EtatPlace.LIBRE
                );

                // 10. Valider la transaction
                conn.commit();

                // 11. Retourner le montant après validation
                return montant;

            } catch (Exception e) {

                // Annuler les modifications en cas d'erreur
                try {
                    conn.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }

                if (e instanceof SQLException ex) throw ex;

                if (e instanceof StationnementIntrouvableException ex) {
                    throw ex;
                }

                if (e instanceof OperationInvalideException ex) {
                    throw ex;
                }

                throw new SQLException(e);
            }
        }
    }

    // Afficher les stationnements de plus de 50 DH
    public List<Stationnement> filtrerStationnementsPlus50DH()
            throws SQLException {

        return DataUtils.filtrer(
                stationnementDAO.findAll(),
                s -> s.getMontant() > 50
        );
    }
}
