package com.gestionevenements.servlet;

import java.io.IOException;
import com.gestionevenements.dao.EventDao;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/supprimer-evenement")
public class DeleteEventServlet extends HttpServlet {
    private final EventDao events = new EventDao();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            events.delete(Integer.parseInt(req.getParameter("id")));
        } catch (NumberFormatException e) {
            res.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        res.sendRedirect(req.getContextPath() + "/events");
    }
}
