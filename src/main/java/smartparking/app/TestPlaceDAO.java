package smartparking.app;

import smartparking.dao.PlaceDAO;
import smartparking.model.Place;

import java.sql.SQLException;
import java.util.List;

public class TestPlaceDAO {

    public static void main(String[] args) {

        PlaceDAO placeDAO = new PlaceDAO();

        try {
            List<Place> places = placeDAO.findAll();

            System.out.println("Liste des places :");

            for (Place place : places) {
                System.out.println(
                        "ID : " + place.getId()
                                + " | Numéro : " + place.getNumero()
                                + " | Type : " + place.getType()
                                + " | État : " + place.getEtat()
                );
            }

            System.out.println("Nombre de places : " + places.size());

        } catch (SQLException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }
}
