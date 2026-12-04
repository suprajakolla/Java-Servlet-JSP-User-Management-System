
package userApp;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@SuppressWarnings("serial")
@WebServlet("/update")
public class UpdateProfileServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse res)
            throws ServletException, IOException {

        res.setHeader("Cache-Control",
                "no-cache, no-store, must-revalidate");
        res.setHeader("Pragma", "no-cache");
        res.setDateHeader("Expires", 0);

        req.setCharacterEncoding("UTF-8");

        HttpSession session = req.getSession(false);

        if (session == null ||
                session.getAttribute("ubean") == null) {

            req.setAttribute("msg", "Session expired...");
            req.setAttribute("type", "edit");
            req.getRequestDispatcher("/Msg.jsp").forward(req, res);
            return;
        }

        UserBean ub = (UserBean) session.getAttribute("ubean");

        String addr = req.getParameter("addr");
        String mid = req.getParameter("mid");
        String phone = req.getParameter("phno");

        if (addr == null || mid == null || phone == null ||
                addr.trim().isEmpty() ||
                mid.trim().isEmpty() ||
                phone.trim().isEmpty()) {

            req.setAttribute("fname", ub.getFname());
            req.setAttribute("msg", "All fields are required.");
            req.getRequestDispatcher("/updateProfile.jsp")
               .forward(req, res);
            return;
        }

        String email = mid.trim();

        if (!email.matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

            req.setAttribute("fname", ub.getFname());
            req.setAttribute("msg", "Please enter a valid email address.");
            req.getRequestDispatcher("/updateProfile.jsp")
               .forward(req, res);
            return;
        }

        long phno;

        try {
            if (!phone.trim().matches("[0-9]{10}")) {
                throw new NumberFormatException();
            }

            phno = Long.parseLong(phone.trim());

        } catch (NumberFormatException e) {

            req.setAttribute("fname", ub.getFname());
            req.setAttribute("msg", "Please enter a valid 10-digit phone number.");
            req.getRequestDispatcher("/updateProfile.jsp")
               .forward(req, res);
            return;
        }

        String oldAddr = ub.getAddr();
        String oldMid = ub.getMid();
        long oldPhno = ub.getPhno();

        ub.setAddr(addr.trim());
        ub.setMid(email.toLowerCase());
        ub.setPhno(phno);

        int result = new UpdateProfileDAO().update(ub);

        if (result > 0) {

            req.setAttribute("fname", ub.getFname());
            req.setAttribute("msg", "Profile Updated Successfully...");

        } else {

            // Restore previous session values
            ub.setAddr(oldAddr);
            ub.setMid(oldMid);
            ub.setPhno(oldPhno);

            req.setAttribute("fname", ub.getFname());
            req.setAttribute("msg",
                    "Profile update failed. Please try again.");
        }

        req.getRequestDispatcher("/updateProfile.jsp")
           .forward(req, res);
    }
}
