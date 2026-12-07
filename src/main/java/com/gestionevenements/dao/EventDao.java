package com.gestionevenements.dao;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.hibernate.SessionFactory;

import com.gestionevenements.model.Event;
import com.gestionevenements.util.HibernateUtil;

import jakarta.persistence.LockModeType;

public class EventDao {
    private final SessionFactory sf = HibernateUtil.get();

    public List<Event> findAll() {
        return sf.fromSession(s ->
            s.createQuery("from Event e order by e.date", Event.class).list());
    }

    public Optional<Event> find(int id) {
        return sf.fromSession(s -> Optional.ofNullable(s.find(Event.class, id)));
    }

    public void save(Event e) {
        sf.inTransaction(s -> s.persist(e));
    }

    public long count() {
        return sf.fromSession(s ->
            s.createQuery("select count(e) from Event e", Long.class).getSingleResult());
    }

    /** Returns null on success, otherwise an error message to show to the admin. */
    public String update(int id, String title, LocalDate date, String location, int capacity) {
        return sf.fromTransaction(s -> {
            // Same lock as BookingDao.book, so nobody books while the capacity changes.
            Event event = s.find(Event.class, id, LockModeType.PESSIMISTIC_WRITE);
            if (event == null) return "Événement introuvable.";
            long booked = s.createQuery("select count(b) from Booking b where b.event.id = :event", Long.class)
                    .setParameter("event", id).getSingleResult();
            if (capacity < booked) {
                return "La capacité ne peut pas être inférieure au nombre d'inscrits (" + booked + ").";
            }
            event.setTitle(title);
            event.setDate(date);
            event.setLocation(location);
            event.setCapacity(capacity);
            return null;
        });
    }

    /** Deletes the event and all its bookings. */
    public void delete(int id) {
        sf.inTransaction(s -> {
            s.createMutationQuery("delete from Booking b where b.event.id = :event")
                    .setParameter("event", id).executeUpdate();
            s.createMutationQuery("delete from Event e where e.id = :event")
                    .setParameter("event", id).executeUpdate();
        });
    }
}
