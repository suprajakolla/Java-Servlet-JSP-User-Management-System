
package userApp;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@SuppressWarnings("serial")
@WebServlet("/view")
public class ViewProfileServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        res.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        res.setHeader("Pragma", "no-cache");
        res.setDateHeader("Expires", 0);

        HttpSession session = req.getSession(false);

        if (session == null || session.getAttribute("ubean") == null) {

            req.setAttribute("msg", "Session expired...");
            req.setAttribute("type", "view");

            req.getRequestDispatcher("/Msg.jsp").forward(req, res);
            return;
        }

        UserBean ub = (UserBean) session.getAttribute("ubean");

        req.setAttribute("fname", ub.getFname());

        req.getRequestDispatcher("/viewProfile.jsp").forward(req, res);
    }
}
