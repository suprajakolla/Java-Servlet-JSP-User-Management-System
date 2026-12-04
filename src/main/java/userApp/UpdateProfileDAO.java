
package userApp;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class UpdateProfileDAO {

    private static final Logger LOGGER =
            Logger.getLogger(UpdateProfileDAO.class.getName());

    public int update(UserBean ub) {

        if (ub == null ||
                ub.getUname() == null ||
                ub.getPword() == null ||
                ub.getMid() == null ||
                ub.getMid().trim().isEmpty()) {

            return 0;
        }

        String email = ub.getMid().trim().toLowerCase();

        // Check whether another user already uses this email
        String duplicateEmailQuery =
                "SELECT COUNT(*) FROM userreg60 " +
                "WHERE LOWER(TRIM(mid)) = ? " +
                "AND LOWER(TRIM(username)) <> LOWER(TRIM(?))";

        // Update profile
        String updateQuery =
                "UPDATE userreg60 SET addr=?, mid=?, phno=? " +
                "WHERE username=? AND password=?";

        try (Connection con = DBConnection.getCon()) {

            if (con == null) {
                return 0;
            }

            // Check duplicate email
            try (PreparedStatement check =
                    con.prepareStatement(duplicateEmailQuery)) {

                check.setString(1, email);
                check.setString(2, ub.getUname());

                try (ResultSet rs = check.executeQuery()) {

                    if (rs.next() && rs.getInt(1) > 0) {

                        LOGGER.info("Email already belongs to another user.");
                        return 0;
                    }
                }
            }

            // Update user details
            try (PreparedStatement ps =
                    con.prepareStatement(updateQuery)) {

                ps.setString(1, ub.getAddr());
                ps.setString(2, email);
                ps.setLong(3, ub.getPhno());
                ps.setString(4, ub.getUname());
                ps.setString(5, ub.getPword());

                int result = ps.executeUpdate();

                if (result > 0) {
                    LOGGER.info("Profile updated successfully.");
                }

                return result;
            }

        } catch (SQLException e) {

            LOGGER.log(
                    Level.SEVERE,
                    "Profile update failed.",
                    e
            );

            return 0;
        }
    }
}
