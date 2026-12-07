package com.gestionevenements.servlet;

import java.io.IOException;
import com.gestionevenements.dao.BookingDao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet({"/mes-inscriptions", "/inscription", "/annuler"})
public class BookingServlet extends HttpServlet {
    private final BookingDao bookings = new BookingDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
        Integer userId = (Integer) req.getSession().getAttribute("userId");
        if (userId == null) {
            res.sendRedirect(req.getContextPath() + "/connexion");
            return;
        }
        req.setAttribute("events", bookings.forUser(userId));
        req.setAttribute("message", req.getSession().getAttribute("bookingMessage"));
        req.getSession().removeAttribute("bookingMessage");
        req.getRequestDispatcher("/WEB-INF/views/mes-inscriptions.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        Integer userId = (Integer) req.getSession().getAttribute("userId");
        if (userId == null) {
            res.sendRedirect(req.getContextPath() + "/connexion");
            return;
        }
        int eventId;
        try {
            eventId = Integer.parseInt(req.getParameter("eventId"));
        } catch (NumberFormatException e) {
            res.sendError(400);
            return;
        }
        if ("/annuler".equals(req.getServletPath())) {
            bookings.cancel(userId, eventId);
        } else if ("/inscription".equals(req.getServletPath())) {
            req.getSession().setAttribute("bookingMessage", bookings.book(userId, eventId));
        }
        res.sendRedirect(req.getContextPath() + "/mes-inscriptions");
    }
}
