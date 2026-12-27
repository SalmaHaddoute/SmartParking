package smartparking.app;

import smartparking.dao.ParkingDAO;
import smartparking.model.Parking;

import java.sql.SQLException;
import java.util.List;

public class TestParkingDAO {

    public static void main(String[] args) {

        ParkingDAO parkingDAO = new ParkingDAO();

        try {
            List<Parking> parkings = parkingDAO.findAll();

            System.out.println("Liste des parkings :");

            for (Parking parking : parkings) {
                System.out.println(
                        "ID : " + parking.getId()
                                + " | Nom : " + parking.getNom()
                                + " | Adresse : " + parking.getAdresse()
                                + " | Capacité : " + parking.getCapacite()
                );
            }

            System.out.println("Nombre de parkings : " + parkings.size());

        } catch (SQLException e) {
            System.out.println("Erreur lors de la récupération : "
                    + e.getMessage());
        }
    }
}
