package com.gestionevenements.servlet;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Optional;
import com.gestionevenements.dao.EventDao;
import com.gestionevenements.model.Event;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/modifier-evenement")
public class EditEventServlet extends HttpServlet {
    private static final String VIEW = "/WEB-INF/views/modifier-evenement.jsp";
    private final EventDao events = new EventDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Optional<Event> event = load(req);
        if (event.isEmpty()) {
            res.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        req.setAttribute("event", event.get());
        req.getRequestDispatcher(VIEW).forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        Optional<Event> current = load(req);
        if (current.isEmpty()) {
            res.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        int id = current.get().getId();
        String title = req.getParameter("nom");
        String location = req.getParameter("lieu");
        String message = "Vérifiez le nom, la date, le lieu et le nombre de places.";
        try {
            String dateText = req.getParameter("date");
            LocalDate date = LocalDate.parse(dateText == null ? "" : dateText);
            int capacity = Integer.parseInt(req.getParameter("places"));
            if (title != null && !title.isBlank() && title.length() <= 255 &&
                    location != null && !location.isBlank() && location.length() <= 255 && capacity > 0) {
                String error = events.update(id, title.trim(), date, location.trim(), capacity);
                if (error == null) {
                    res.sendRedirect(req.getContextPath() + "/events?id=" + id);
                    return;
                }
                message = error;
            }
        } catch (DateTimeParseException | NumberFormatException ignored) {
            // Show the same form again for invalid dates and capacities.
        }
        req.setAttribute("message", message);
        req.setAttribute("event", current.get());
        req.getRequestDispatcher(VIEW).forward(req, res);
    }

    private Optional<Event> load(HttpServletRequest req) {
        String raw = req.getParameter("id");
        if (raw == null) return Optional.empty();
        try {
            return events.find(Integer.parseInt(raw.trim()));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }
}
