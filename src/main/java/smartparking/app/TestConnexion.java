package smartparking.app;

import smartparking.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.SQLException;

public class TestConnexion {

    public static void main(String[] args) {

        try (Connection connexion = DatabaseConnection.getConnection()) {

            if (connexion != null) {
                System.out.println("Connexion MySQL réussie !");
                System.out.println("Base de données : "
                        + connexion.getCatalog());
            }

        } catch (SQLException e) {
            System.out.println("Échec de la connexion !");
            System.out.println("Erreur : " + e.getMessage());
        }
    }
}
