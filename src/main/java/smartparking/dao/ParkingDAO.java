
package smartparking.dao;

import smartparking.model.Parking;
import smartparking.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ParkingDAO implements Repository<Parking, Long> {

    // Ajouter un parking et récupérer son ID généré
    @Override
    public void save(Parking parking) throws SQLException {

        String sql = "INSERT INTO PARKING (nom, adresse, capacite) VALUES (?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, parking.getNom());
            ps.setString(2, parking.getAdresse());
            ps.setInt(3, parking.getCapacite());

            ps.executeUpdate();

            // Récupérer l'ID généré par MySQL
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    parking.setId(rs.getLong(1));
                } else {
                    throw new SQLException("Échec de récupération de l'ID généré.");
                }
            }
        }
    }

    // Chercher un parking par ID
    @Override
    public Optional<Parking> findById(Long id) throws SQLException {

        String sql = "SELECT * FROM PARKING WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Parking p = new Parking(
                            rs.getLong("id"),
                            rs.getString("nom"),
                            rs.getString("adresse"),
                            rs.getInt("capacite")
                    );

                    return Optional.of(p);
                }
            }
        }

        return Optional.empty();
    }

    // Récupérer tous les parkings
    @Override
    public List<Parking> findAll() throws SQLException {

        List<Parking> parkings = new ArrayList<>();

        String sql = "SELECT * FROM PARKING";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Parking p = new Parking(
                        rs.getLong("id"),
                        rs.getString("nom"),
                        rs.getString("adresse"),
                        rs.getInt("capacite")
                );

                parkings.add(p);
            }
        }

        return parkings;
    }

    // Modifier un parking
    @Override
    public void update(Parking parking) throws SQLException {

        String sql = "UPDATE PARKING SET nom = ?, adresse = ?, capacite = ? WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, parking.getNom());
            ps.setString(2, parking.getAdresse());
            ps.setInt(3, parking.getCapacite());
            ps.setLong(4, parking.getId());

            ps.executeUpdate();
        }
    }

    // Supprimer un parking
    @Override
    public void delete(Long id) throws SQLException {

        String sql = "DELETE FROM PARKING WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }
}
