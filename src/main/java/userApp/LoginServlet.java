
package userApp;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@SuppressWarnings("serial")
@WebServlet("/log")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws IOException, ServletException {

        req.setCharacterEncoding("UTF-8");

        res.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        res.setHeader("Pragma", "no-cache");
        res.setDateHeader("Expires", 0);

        String name = req.getParameter("uname");
        String pword = req.getParameter("pword");

        if (name == null || name.trim().isEmpty() ||
            pword == null || pword.isEmpty()) {

            req.setAttribute("msg", "Please enter username and password.");
            req.setAttribute("type", "login");
            req.getRequestDispatcher("/Msg.jsp").forward(req, res);
            return;
        }

        UserBean ub = new LoginDAO().login(name.trim(), pword);

        if (ub == null) {

            req.setAttribute("msg", "Invalid Username or Password...");
            req.setAttribute("type", "login");
            req.getRequestDispatcher("/Msg.jsp").forward(req, res);
            return;
        }

        // Create a fresh session after successful authentication
        HttpSession oldSession = req.getSession(false);

        if (oldSession != null) {
            oldSession.invalidate();
        }

        HttpSession session = req.getSession(true);
        session.setAttribute("ubean", ub);
        session.setMaxInactiveInterval(15 * 60);

        // Store first name in cookie
        String fname = URLEncoder.encode(
                ub.getFname() == null ? "" : ub.getFname(),
                StandardCharsets.UTF_8
        );

        Cookie ck = new Cookie("fname", fname);
        ck.setMaxAge(15 * 60);
        ck.setHttpOnly(true);
        ck.setSecure(req.isSecure());
        ck.setPath(req.getContextPath().isEmpty() ? "/" : req.getContextPath());

        res.addCookie(ck);

        req.getRequestDispatcher("/login.jsp").forward(req, res);
    }
}
