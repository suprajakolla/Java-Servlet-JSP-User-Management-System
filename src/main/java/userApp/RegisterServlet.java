
package userApp;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@SuppressWarnings("serial")
@WebServlet("/reg")
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse res)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String uname = req.getParameter("uname");
        String phone = req.getParameter("phno");
        String email = req.getParameter("mid");
        String password = req.getParameter("pword");
        String confirmPassword = req.getParameter("cpword");

        // Validate username
        if (uname == null || uname.trim().isEmpty()) {
            req.setAttribute("msg", "Username cannot be empty.");
            req.getRequestDispatcher("/register.jsp").forward(req, res);
            return;
        }

        // Validate password confirmation
        if (password == null || confirmPassword == null ||
            !confirmPassword.equals(password)) {

            req.setAttribute("msg", "Passwords do not match.");
            req.getRequestDispatcher("/register.jsp").forward(req, res);
            return;
        }

        // Validate phone number
        if (phone == null || !phone.matches("[0-9]{10}")) {
            req.setAttribute("msg",
                    "Phone number must contain exactly 10 digits.");
            req.getRequestDispatcher("/register.jsp").forward(req, res);
            return;
        }

        // Validate email
        if (email == null ||
            !email.trim().matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

            req.setAttribute("msg", "Please enter a valid email address.");
            req.getRequestDispatcher("/register.jsp").forward(req, res);
            return;
        }

        // Validate password strength
        String passwordPattern =
                "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)"
              + "(?=.*[@#$%&*!])[A-Za-z\\d@#$%&*!]{8,}$";

        if (!password.matches(passwordPattern)) {
            req.setAttribute("msg",
                    "Password must contain at least 8 characters, "
                  + "one uppercase, one lowercase, one number "
                  + "and one special character.");

            req.getRequestDispatcher("/register.jsp").forward(req, res);
            return;
        }

        // Create UserBean object
        UserBean ub = new UserBean();

        ub.setUname(uname.trim());
        ub.setPword(password);
        ub.setFname(req.getParameter("fname"));
        ub.setLname(req.getParameter("lname"));
        ub.setAddr(req.getParameter("addr"));
        ub.setMid(email.trim().toLowerCase());
        ub.setPhno(Long.parseLong(phone));

        // Call RegisterDAO
        int k = new RegisterDAO().insert(ub);

        // Registration result
        if (k > 0) {
            req.setAttribute("msg", "User Registered successfully....");
        } else if (k == -1) {
            req.setAttribute("msg",
                    "Username already exists. Please choose another username.");
        } else if (k == -2) {
            req.setAttribute("msg",
                    "Email ID already exists. Please use another email.");
        } else {
            req.setAttribute("msg", "User Registration failed.");
        }

        req.getRequestDispatcher("/register.jsp").forward(req, res);
    }
}
