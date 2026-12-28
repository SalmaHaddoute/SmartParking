package smartparking.dao;

import smartparking.model.Place;
import smartparking.model.Parking;
import smartparking.enums.TypePlace;
import smartparking.enums.EtatPlace;
import smartparking.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PlaceDAO implements Repository<Place, Long> {

    // Ajouter une place et récupérer son ID généré
    @Override
    public void save(Place place) throws SQLException {

        String sql = """
            INSERT INTO PLACE
            (numero, type, etat, parking_id)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, place.getNumero());
            ps.setString(2, place.getType().name());
            ps.setString(3, place.getEtat().name());
            ps.setLong(4, place.getParking().getId());

            ps.executeUpdate();

            // Récupérer l'ID généré par MySQL
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    place.setId(rs.getLong(1));
                } else {
                    throw new SQLException("Échec de récupération de l'ID généré.");
                }
            }
        }
    }

    // Rechercher une place par ID
    @Override
    public Optional<Place> findById(Long id) throws SQLException {

        String sql = """
            SELECT pl.*, p.nom, p.adresse, p.capacite
            FROM PLACE pl
            JOIN PARKING p ON pl.parking_id = p.id
            WHERE pl.id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapPlace(rs));
                }
            }
        }

        return Optional.empty();
    }

    // Afficher toutes les places
    @Override
    public List<Place> findAll() throws SQLException {

        List<Place> places = new ArrayList<>();

        String sql = """
            SELECT pl.*, p.nom, p.adresse, p.capacite
            FROM PLACE pl
            JOIN PARKING p ON pl.parking_id = p.id
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                places.add(mapPlace(rs));
            }
        }

        return places;
    }

    // Modifier une place
    @Override
    public void update(Place place) throws SQLException {

        String sql = """
            UPDATE PLACE
            SET numero = ?, type = ?, etat = ?, parking_id = ?
            WHERE id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, place.getNumero());
            ps.setString(2, place.getType().name());
            ps.setString(3, place.getEtat().name());
            ps.setLong(4, place.getParking().getId());
            ps.setLong(5, place.getId());

            ps.executeUpdate();
        }
    }

    // Supprimer une place
    @Override
    public void delete(Long id) throws SQLException {

        String sql = "DELETE FROM PLACE WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    // Transformer ResultSet en objet Place
    private Place mapPlace(ResultSet rs) throws SQLException {

        Parking parking = new Parking(
                rs.getLong("parking_id"),
                rs.getString("nom"),
                rs.getString("adresse"),
                rs.getInt("capacite")
        );

        return new Place(
                rs.getLong("id"),
                rs.getInt("numero"),
                TypePlace.valueOf(rs.getString("type")),
                EtatPlace.valueOf(rs.getString("etat")),
                parking
        );
    }

    // Modifier l'état d'une place avec une Connection externe
    // Cette méthode sera utilisée dans une Transaction
    public void updateEtat(Connection conn, Long id, EtatPlace etat)
            throws SQLException {

        String sql = "UPDATE PLACE SET etat = ? WHERE id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, etat.name());
            ps.setLong(2, id);

            int lignesModifiees = ps.executeUpdate();

            if (lignesModifiees != 1) {
                throw new SQLException("La modification de l'état de la place a échoué.");
            }
        }
    }

    // Récupérer les places d'un parking donné
    // Utilisée dans StationnementService
    public List<Place> findAllByParkingId(
            Connection conn, Long parkingId) throws SQLException {

        List<Place> places = new ArrayList<>();

        String sql = """
            SELECT pl.*, p.nom, p.adresse, p.capacite
            FROM PLACE pl
            JOIN PARKING p ON pl.parking_id = p.id
            WHERE pl.parking_id = ?
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, parkingId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    places.add(mapPlace(rs));
                }
            }
        }

        return places;
    }

    // Récupérer les places d'un parking avec verrouillage SQL
    public List<Place> findAllByParkingIdForUpdate(
            Connection conn, Long parkingId) throws SQLException {

        List<Place> places = new ArrayList<>();

        String sql = """
        SELECT pl.*, p.nom, p.adresse, p.capacite
        FROM PLACE pl
        JOIN PARKING p ON pl.parking_id = p.id
        WHERE pl.parking_id = ?
        AND pl.etat = 'LIBRE'
        ORDER BY pl.id
        FOR UPDATE
        """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, parkingId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    places.add(mapPlace(rs));
                }
            }
        }

        return places;
    }

}
