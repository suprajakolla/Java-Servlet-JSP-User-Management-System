
package userApp;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.mindrot.jbcrypt.BCrypt;

public class LoginDAO {

    private static final Logger LOGGER =
            Logger.getLogger(LoginDAO.class.getName());

    public UserBean login(String name, String word) {

        // Validate input
        if (name == null || name.trim().isEmpty() ||
                word == null || word.isEmpty()) {
            return null;
        }

        String selectQuery =
                "SELECT * FROM userreg60 WHERE username = ?";

        String updateQuery =
                "UPDATE userreg60 SET password = ? " +
                "WHERE username = ? AND password = ?";

        try (Connection con = DBConnection.getCon()) {

            if (con == null) {
                return null;
            }

            try (PreparedStatement ps =
                    con.prepareStatement(selectQuery)) {

                ps.setString(1, name.trim());

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        return null;
                    }

                    String storedPassword = rs.getString("password");

                    // Check whether password is BCrypt hashed
                    boolean isBCrypt =
                            storedPassword != null &&
                            (storedPassword.startsWith("$2a$") ||
                             storedPassword.startsWith("$2b$") ||
                             storedPassword.startsWith("$2y$"));

                    boolean valid = false;

                    if (isBCrypt) {

                        valid = BCrypt.checkpw(word, storedPassword);

                    } else if (storedPassword != null) {

                        // Temporary support for old plain-text passwords
                        valid = storedPassword.equals(word);
                    }

                    if (!valid) {
                        return null;
                    }

                    // Upgrade old plain-text password to BCrypt
                    if (!isBCrypt) {

                        String newPassword =
                                BCrypt.hashpw(word, BCrypt.gensalt());

                        try (PreparedStatement update =
                                con.prepareStatement(updateQuery)) {

                            update.setString(1, newPassword);
                            update.setString(2, name.trim());
                            update.setString(3, storedPassword);

                            int updated = update.executeUpdate();

                            if (updated == 1) {
                                storedPassword = newPassword;
                            } else {
                                LOGGER.warning(
                                    "Password upgrade was not completed."
                                );
                            }

                        } catch (SQLException e) {

                            LOGGER.log(
                                Level.WARNING,
                                "Password upgrade failed.",
                                e
                            );
                        }
                    }

                    // Create UserBean
                    UserBean user = new UserBean();

                    user.setUname(rs.getString("username"));
                    user.setPword(storedPassword);
                    user.setFname(rs.getString("fname"));
                    user.setLname(rs.getString("lname"));
                    user.setAddr(rs.getString("addr"));
                    user.setMid(rs.getString("mid"));
                    user.setPhno(rs.getLong("phno"));

                    return user;
                }
            }

        } catch (Exception e) {

            LOGGER.log(
                Level.SEVERE,
                "Login operation failed.",
                e
            );

            return null;
        }
    }
}
