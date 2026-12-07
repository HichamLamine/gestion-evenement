package com.gestionevenements.servlet;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import com.gestionevenements.dao.EventDao;
import com.gestionevenements.model.Event;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/ajouter-evenement")
public class CreateEventServlet extends HttpServlet {
    private final EventDao events = new EventDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/ajouter-evenement.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String title = req.getParameter("nom");
        String location = req.getParameter("lieu");
        try {
            String dateText = req.getParameter("date");
            LocalDate date = LocalDate.parse(dateText == null ? "" : dateText);
            int capacity = Integer.parseInt(req.getParameter("places"));
            if (title != null && !title.isBlank() && title.length() <= 255 &&
                    location != null && !location.isBlank() && location.length() <= 255 && capacity > 0) {
                Event event = new Event(0, title.trim(), date, location.trim(), capacity);
                events.save(event);
                res.sendRedirect(req.getContextPath() + "/events?id=" + event.getId());
                return;
            }
        } catch (DateTimeParseException | NumberFormatException ignored) {
            // Show the same form for invalid dates and capacities.
        }
        req.setAttribute("message", "Vérifiez le nom, la date, le lieu et le nombre de places.");
        doGet(req, res);
    }
}
