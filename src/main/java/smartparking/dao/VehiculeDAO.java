package smartparking.dao;

import smartparking.model.Vehicule;
import smartparking.enums.TypeVehicule;
import smartparking.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class VehiculeDAO implements Repository<Vehicule, Long> {

    // Ajouter un véhicule et récupérer son ID généré
    @Override
    public void save(Vehicule vehicule) throws SQLException {

        String sql = """
            INSERT INTO VEHICULE
            (immatriculation, proprietaire, type, autorisation_pmr)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, vehicule.getImmatriculation());
            ps.setString(2, vehicule.getProprietaire());
            ps.setString(3, vehicule.getType().name());
            ps.setBoolean(4, vehicule.isAutorisationPMR());

            ps.executeUpdate();

            // Récupérer l'ID généré par MySQL
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    vehicule.setId(rs.getLong(1));
                } else {
                    throw new SQLException("Échec de récupération de l'ID généré.");
                }
            }
        }
    }

    // Rechercher un véhicule par ID
    @Override
    public Optional<Vehicule> findById(Long id) throws SQLException {

        String sql = "SELECT * FROM VEHICULE WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapVehicule(rs));
                }
            }
        }

        return Optional.empty();
    }
    // Rechercher un véhicule par immatriculation
    public Optional<Vehicule> findByImmatriculation(String immatriculation)
            throws SQLException {

        String sql = "SELECT * FROM VEHICULE WHERE immatriculation = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, immatriculation);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapVehicule(rs));
                }
            }
        }

        return Optional.empty();
    }

    // Afficher tous les véhicules
    @Override
    public List<Vehicule> findAll() throws SQLException {

        List<Vehicule> vehicules = new ArrayList<>();

        String sql = "SELECT * FROM VEHICULE";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                vehicules.add(mapVehicule(rs));
            }
        }

        return vehicules;
    }

    // Modifier un véhicule
    @Override
    public void update(Vehicule vehicule) throws SQLException {

        String sql = """
            UPDATE VEHICULE
            SET immatriculation = ?, proprietaire = ?,
                type = ?, autorisation_pmr = ?
            WHERE id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, vehicule.getImmatriculation());
            ps.setString(2, vehicule.getProprietaire());
            ps.setString(3, vehicule.getType().name());
            ps.setBoolean(4, vehicule.isAutorisationPMR());
            ps.setLong(5, vehicule.getId());

            ps.executeUpdate();
        }
    }

    // Supprimer un véhicule
    @Override
    public void delete(Long id) throws SQLException {

        String sql = "DELETE FROM VEHICULE WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    // Transformer ResultSet en objet Vehicule
    private Vehicule mapVehicule(ResultSet rs) throws SQLException {

        return new Vehicule(
                rs.getLong("id"),
                rs.getString("immatriculation"),
                rs.getString("proprietaire"),
                TypeVehicule.valueOf(rs.getString("type")),
                rs.getBoolean("autorisation_pmr")
        );
    }

}
