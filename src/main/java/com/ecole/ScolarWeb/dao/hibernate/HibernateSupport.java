package com.ecole.ScolarWeb.dao.hibernate;

import com.ecole.ScolarWeb.dao.DAOException;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.function.Function;

final class HibernateSupport {
    private HibernateSupport() { }

    static <T> T lire(SessionFactory factory, String message, Function<Session, T> operation) {
        try (Session session = factory.openSession()) {
            return operation.apply(session);
        } catch (RuntimeException e) {
            if (e instanceof DAOException daoException) throw daoException;
            throw new DAOException(message, e);
        }
    }

    static <T> T ecrire(SessionFactory factory, String message, Function<Session, T> operation) {
        try (Session session = factory.openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                T resultat = operation.apply(session);
                transaction.commit();
                return resultat;
            } catch (RuntimeException e) {
                if (transaction.isActive()) transaction.rollback();
                if (e instanceof DAOException daoException) throw daoException;
                throw new DAOException(message, e);
            }
        } catch (RuntimeException e) {
            if (e instanceof DAOException daoException) throw daoException;
            throw new DAOException(message, e);
        }
    }
}
