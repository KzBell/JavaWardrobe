package bell;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Connect {
    public static Connection connect() {
        Connection conn = null;
        try {
            //Path to the SQLite file
            conn = DriverManager.getConnection("jdbc:sqlite:wardrobe.db");
        } catch (SQLException e) {
            System.out.println("Error making a connection");
        }

        return conn;
    }
}
