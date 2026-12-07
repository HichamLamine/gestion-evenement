package com.gestionevenements.dao;

import java.util.List;
import com.gestionevenements.model.*;
import com.gestionevenements.util.HibernateUtil;
import jakarta.persistence.LockModeType;

public class BookingDao {
    public List<Event> forUser(int userId) {
        return HibernateUtil.get().fromSession(s -> s.createQuery(
                "select b.event from Booking b where b.user.id = :user order by b.event.date", Event.class)
                .setParameter("user", userId).list());
    }

    public String book(int userId, int eventId) {
        return HibernateUtil.get().fromTransaction(s -> {
            // Check capacity one request at a time for this event.
            Event event = s.find(Event.class, eventId, LockModeType.PESSIMISTIC_WRITE);
            if (event == null) return "Événement introuvable.";
            long existing = s.createQuery(
                    "select count(b) from Booking b where b.event.id = :event and b.user.id = :user", Long.class)
                    .setParameter("event", eventId).setParameter("user", userId).getSingleResult();
            if (existing > 0) return "Vous êtes déjà inscrit à cet événement.";
            long booked = s.createQuery("select count(b) from Booking b where b.event.id = :event", Long.class)
                    .setParameter("event", eventId).getSingleResult();
            if (booked >= event.getCapacity()) return "Cet événement est complet.";
            s.persist(new Booking(s.getReference(User.class, userId), event));
            return "Inscription confirmée.";
        });
    }

    public void cancel(int userId, int eventId) {
        HibernateUtil.get().inTransaction(s -> s.createMutationQuery(
                "delete from Booking b where b.user.id = :user and b.event.id = :event")
                .setParameter("user", userId).setParameter("event", eventId).executeUpdate());
    }
}
