package smartparking.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    // Informations de connexion à MySQL
    private static final String URL =
            "jdbc:mysql://localhost:3306/smartparking";

    private static final String USER = "root";
    private static final String PASSWORD = "MOT_DE_PASSE";

    // Méthode pour établir la connexion
    public static Connection getConnection() throws SQLException {

        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
