package smartparking.app;

import smartparking.dao.VehiculeDAO;
import smartparking.model.Vehicule;

import java.sql.SQLException;
import java.util.List;

public class TestVehiculeDAO {

    public static void main(String[] args) {

        VehiculeDAO vehiculeDAO = new VehiculeDAO();

        try {
            List<Vehicule> vehicules = vehiculeDAO.findAll();

            System.out.println("Liste des véhicules :");

            for (Vehicule v : vehicules) {
                System.out.println(
                        "ID : " + v.getId()
                                + " | Immatriculation : " + v.getImmatriculation()
                                + " | Propriétaire : " + v.getProprietaire()
                                + " | Type : " + v.getType()
                                + " | Autorisation PMR : " + v.isAutorisationPMR()
                );
            }

            System.out.println("Nombre de véhicules : " + vehicules.size());

        } catch (SQLException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }
}
