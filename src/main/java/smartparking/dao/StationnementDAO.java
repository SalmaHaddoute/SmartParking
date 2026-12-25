
package smartparking.dao;

import smartparking.model.*;
import smartparking.enums.*;
import smartparking.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StationnementDAO
        implements Repository<Stationnement, Long> {

    // Ajouter un stationnement et récupérer son ID
    @Override
    public void save(Stationnement s) throws SQLException {

        String sql = """
            INSERT INTO STATIONNEMENT
            (date_entree, date_sortie, montant,
             vehicule_id, place_id, statut)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setTimestamp(1, Timestamp.valueOf(s.getDateEntree()));

            if (s.getDateSortie() == null) {
                ps.setNull(2, Types.TIMESTAMP);
            } else {
                ps.setTimestamp(2, Timestamp.valueOf(s.getDateSortie()));
            }

            ps.setDouble(3, s.getMontant());
            ps.setLong(4, s.getVehicule().getId());
            ps.setLong(5, s.getPlace().getId());
            ps.setString(6, s.getStatut().name());

            ps.executeUpdate();

            // Récupérer l'ID généré par MySQL
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    s.setId(rs.getLong(1));
                } else {
                    throw new SQLException("Échec de récupération de l'ID généré.");
                }
            }
        }
    }

    // Rechercher un stationnement par ID
    @Override
    public Optional<Stationnement> findById(Long id)
            throws SQLException {

        String sql = """
            SELECT s.*, v.immatriculation, v.proprietaire,
                   v.type, v.autorisation_pmr,
                   pl.numero, pl.type AS type_place,
                   pl.etat, pl.parking_id,
                   p.nom, p.adresse, p.capacite
            FROM STATIONNEMENT s
            JOIN VEHICULE v ON s.vehicule_id = v.id
            JOIN PLACE pl ON s.place_id = pl.id
            JOIN PARKING p ON pl.parking_id = p.id
            WHERE s.id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapStationnement(rs));
                }
            }
        }

        return Optional.empty();
    }

    // Afficher tous les stationnements
    @Override
    public List<Stationnement> findAll() throws SQLException {

        List<Stationnement> liste = new ArrayList<>();

        String sql = """
            SELECT s.*, v.immatriculation, v.proprietaire,
                   v.type, v.autorisation_pmr,
                   pl.numero, pl.type AS type_place,
                   pl.etat, pl.parking_id,
                   p.nom, p.adresse, p.capacite
            FROM STATIONNEMENT s
            JOIN VEHICULE v ON s.vehicule_id = v.id
            JOIN PLACE pl ON s.place_id = pl.id
            JOIN PARKING p ON pl.parking_id = p.id
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                liste.add(mapStationnement(rs));
            }
        }

        return liste;
    }

    // Modifier un stationnement
    @Override
    public void update(Stationnement s) throws SQLException {

        String sql = """
            UPDATE STATIONNEMENT
            SET date_entree = ?, date_sortie = ?,
                montant = ?, vehicule_id = ?,
                place_id = ?, statut = ?
            WHERE id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setTimestamp(1, Timestamp.valueOf(s.getDateEntree()));

            if (s.getDateSortie() == null) {
                ps.setNull(2, Types.TIMESTAMP);
            } else {
                ps.setTimestamp(2, Timestamp.valueOf(s.getDateSortie()));
            }

            ps.setDouble(3, s.getMontant());
            ps.setLong(4, s.getVehicule().getId());
            ps.setLong(5, s.getPlace().getId());
            ps.setString(6, s.getStatut().name());
            ps.setLong(7, s.getId());

            ps.executeUpdate();
        }
    }

    // Supprimer un stationnement
    @Override
    public void delete(Long id) throws SQLException {

        String sql = "DELETE FROM STATIONNEMENT WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    // Transformer ResultSet en objet Stationnement
    private Stationnement mapStationnement(ResultSet rs)
            throws SQLException {

        Vehicule vehicule = new Vehicule(
                rs.getLong("vehicule_id"),
                rs.getString("immatriculation"),
                rs.getString("proprietaire"),
                TypeVehicule.valueOf(rs.getString("type")),
                rs.getBoolean("autorisation_pmr")
        );

        Parking parking = new Parking(
                rs.getLong("parking_id"),
                rs.getString("nom"),
                rs.getString("adresse"),
                rs.getInt("capacite")
        );

        Place place = new Place(
                rs.getLong("place_id"),
                rs.getInt("numero"),
                TypePlace.valueOf(rs.getString("type_place")),
                EtatPlace.valueOf(rs.getString("etat")),
                parking
        );

        Timestamp sortie = rs.getTimestamp("date_sortie");

        return new Stationnement(
                rs.getLong("id"),
                rs.getTimestamp("date_entree").toLocalDateTime(),
                sortie == null ? null : sortie.toLocalDateTime(),
                rs.getDouble("montant"),
                vehicule,
                place,
                StatutStationnement.valueOf(rs.getString("statut"))
        );
    }

    // Modifier un stationnement avec une Connection externe
    // Utilisée dans une Transaction
    public void update(Connection conn, Stationnement s)
            throws SQLException {

        String sql = """
            UPDATE STATIONNEMENT
            SET date_sortie = ?, montant = ?, statut = ?
            WHERE id = ?
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setTimestamp(1, Timestamp.valueOf(s.getDateSortie()));
            ps.setDouble(2, s.getMontant());
            ps.setString(3, s.getStatut().name());
            ps.setLong(4, s.getId());

            int lignesModifiees = ps.executeUpdate();

            if (lignesModifiees != 1) {
                throw new SQLException("La modification du stationnement a échoué.");
            }
        }
    }

    // Ajouter un stationnement avec une Connection externe
    // Utilisée dans une Transaction
    public void save(Connection conn, Stationnement s)
            throws SQLException {

        String sql = """
            INSERT INTO STATIONNEMENT
            (date_entree, date_sortie, montant,
             vehicule_id, place_id, statut)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        try (PreparedStatement ps = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setTimestamp(1, Timestamp.valueOf(s.getDateEntree()));
            ps.setNull(2, Types.TIMESTAMP);
            ps.setDouble(3, s.getMontant());
            ps.setLong(4, s.getVehicule().getId());
            ps.setLong(5, s.getPlace().getId());
            ps.setString(6, s.getStatut().name());

            ps.executeUpdate();

            // Récupérer l'ID généré par MySQL
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    s.setId(rs.getLong(1));
                } else {
                    throw new SQLException("Échec de récupération de l'ID généré.");
                }
            }
        }
    }

    // Vérifier si un véhicule possède un stationnement actif
    public boolean existeStationnementActif(
            Connection conn, Long vehiculeId) throws SQLException {

        String sql = """
            SELECT COUNT(*)
            FROM STATIONNEMENT
            WHERE vehicule_id = ?
            AND statut = 'ACTIF'
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, vehiculeId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    // Rechercher le stationnement actif d'un véhicule
    public Optional<Stationnement> findActiveByVehicule(
            Connection conn, Long vehiculeId) throws SQLException {

        String sql = """
            SELECT s.*, v.immatriculation, v.proprietaire,
                   v.type, v.autorisation_pmr,
                   pl.numero, pl.type AS type_place,
                   pl.etat, pl.parking_id,
                   p.nom, p.adresse, p.capacite
            FROM STATIONNEMENT s
            JOIN VEHICULE v ON s.vehicule_id = v.id
            JOIN PLACE pl ON s.place_id = pl.id
            JOIN PARKING p ON pl.parking_id = p.id
            WHERE s.vehicule_id = ?
            AND s.statut = 'ACTIF'
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, vehiculeId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapStationnement(rs));
                }
            }
        }

        return Optional.empty();
    }
}
