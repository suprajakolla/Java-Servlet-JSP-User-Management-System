
package userApp;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DBConnection {

    private static final Logger LOGGER =
            Logger.getLogger(DBConnection.class.getName());

    public static Connection getCon() {

        try {

            Class.forName(DBInfo.getDriver());

            Connection con = DriverManager.getConnection(
                    DBInfo.getDbUrl(),
                    DBInfo.getUsername(),
                    DBInfo.getPassword()
            );

            LOGGER.info("Database connected successfully.");

            return con;

        } catch (ClassNotFoundException e) {

            LOGGER.log(
                    Level.SEVERE,
                    "Database JDBC driver not found.",
                    e
            );

            return null;

        } catch (SQLException e) {

            LOGGER.log(
                    Level.SEVERE,
                    "Database connection failed.",
                    e
            );

            return null;

        } catch (IllegalStateException e) {

            LOGGER.log(
                    Level.SEVERE,
                    "Database configuration error.",
                    e
            );

            return null;
        }
    }
}
