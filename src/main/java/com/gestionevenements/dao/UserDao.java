package com.gestionevenements.dao;

import com.gestionevenements.model.User;
import com.gestionevenements.util.HibernateUtil;
import org.hibernate.exception.ConstraintViolationException;

public class UserDao {
    public User findByEmail(String email) {
        return HibernateUtil.get().fromSession(s -> s.createQuery(
                "from User where email = :email", User.class)
                .setParameter("email", email).uniqueResult());
    }

    public boolean create(User user) {
        try {
            HibernateUtil.get().inTransaction(s -> s.persist(user));
            return true;
        } catch (ConstraintViolationException duplicateEmail) {
            return false;
        }
    }
}
