package com.gestionevenements.servlet;

import java.io.IOException;
import java.util.Locale;
import com.gestionevenements.dao.UserDao;
import com.gestionevenements.model.User;
import com.gestionevenements.util.Passwords;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet({"/connexion", "/register", "/login", "/logout"})
public class AccountServlet extends HttpServlet {
    private final UserDao users = new UserDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
        String view = "/register".equals(req.getServletPath()) ? "inscription" : "connexion";
        req.getRequestDispatcher("/WEB-INF/views/" + view + ".jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
        req.setCharacterEncoding("UTF-8");
        if ("/logout".equals(req.getServletPath())) {
            req.getSession().invalidate();
            res.sendRedirect(req.getContextPath() + "/events");
            return;
        }
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        if (email == null || email.isBlank() || email.length() > 255 || password == null || password.isBlank()) {
            req.setAttribute("message", "Renseignez votre email et votre mot de passe.");
        } else {
            email = email.trim().toLowerCase(Locale.ROOT);
            if ("/register".equals(req.getServletPath())) {
                String name = req.getParameter("nom");
                if (name == null || name.isBlank() || name.length() > 255 || !password.equals(req.getParameter("confirmation"))) {
                    req.setAttribute("message", "Vérifiez votre nom et la confirmation du mot de passe.");
                } else if (users.create(new User(name.trim(), email, Passwords.hash(password)))) {
                    res.sendRedirect(req.getContextPath() + "/connexion");
                    return;
                } else {
                    req.setAttribute("message", "Cet email est déjà utilisé.");
                }
            } else {
                User user = users.findByEmail(email);
                if (user != null && Passwords.matches(password, user.getPasswordHash())) {
                    req.getSession().setAttribute("userId", user.getId());
                    req.getSession().setAttribute("role", user.getRole());
                    req.changeSessionId();
                    res.sendRedirect(req.getContextPath() + "/events");
                    return;
                }
                req.setAttribute("message", "Email ou mot de passe incorrect.");
            }
        }
        doGet(req, res);
    }
}
