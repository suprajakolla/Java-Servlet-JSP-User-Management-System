
package userApp;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.mindrot.jbcrypt.BCrypt;

public class RegisterDAO {

    private static final Logger LOGGER =
            Logger.getLogger(RegisterDAO.class.getName());

    public int insert(UserBean ub) {

        // Validate input
        if (ub == null ||
                ub.getUname() == null ||
                ub.getUname().trim().isEmpty() ||
                ub.getPword() == null ||
                ub.getPword().isEmpty() ||
                ub.getMid() == null ||
                ub.getMid().trim().isEmpty()) {

            return 0;
        }

        // Normalize username and email
        String username = ub.getUname().trim();
        String email = ub.getMid().trim().toLowerCase();

        // Check username
        String usernameQuery =
                "SELECT COUNT(*) FROM userreg60 " +
                "WHERE LOWER(TRIM(username)) = ?";

        // Check email
        String emailQuery =
                "SELECT COUNT(*) FROM userreg60 " +
                "WHERE LOWER(TRIM(mid)) = ?";

        // Insert user
        String insertQuery =
                "INSERT INTO userreg60 " +
                "(username, password, fname, lname, addr, mid, phno) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getCon()) {

            if (con == null) {
                LOGGER.severe("Database connection failed.");
                return 0;
            }

            // Check duplicate username
            try (PreparedStatement check =
                    con.prepareStatement(usernameQuery)) {

                check.setString(1, username.toLowerCase());

                try (ResultSet rs = check.executeQuery()) {

                    if (rs.next() && rs.getInt(1) > 0) {

                        LOGGER.info("Username already exists.");
                        return -1;
                    }
                }
            }

            // Check duplicate email
            try (PreparedStatement check =
                    con.prepareStatement(emailQuery)) {

                check.setString(1, email);

                try (ResultSet rs = check.executeQuery()) {

                    if (rs.next() && rs.getInt(1) > 0) {

                        LOGGER.info("Email already exists.");
                        return -2;
                    }
                }
            }

            // Encrypt password using BCrypt
            String hashedPassword =
                    BCrypt.hashpw(ub.getPword(), BCrypt.gensalt());

            // Insert new user record
            try (PreparedStatement ps =
                    con.prepareStatement(insertQuery)) {

                ps.setString(1, username);
                ps.setString(2, hashedPassword);
                ps.setString(3, ub.getFname());
                ps.setString(4, ub.getLname());
                ps.setString(5, ub.getAddr());
                ps.setString(6, email);
                ps.setLong(7, ub.getPhno());

                int result = ps.executeUpdate();

                if (result > 0) {
                    LOGGER.info("User registration successful.");
                }

                return result;
            }

        } catch (SQLException e) {

            LOGGER.log(
                    Level.SEVERE,
                    "Database error during registration.",
                    e
            );

            return 0;

        } catch (Exception e) {

            LOGGER.log(
                    Level.SEVERE,
                    "Registration operation failed.",
                    e
            );

            return 0;
        }
    }
}
