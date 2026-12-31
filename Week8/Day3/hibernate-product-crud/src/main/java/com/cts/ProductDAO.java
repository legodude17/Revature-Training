package com.cts;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;

public class ProductDAO {
    public static void insert(Product product) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession();) {

            transaction = session.beginTransaction();

            session.persist(product);

            transaction.commit();
        } catch ( Exception e ) {
            System.out.println(e);
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
        }
    }

    public static List<Product> readAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession();) {
            return session.createQuery("FROM Product", Product.class).list();
        }
    }

    public static Product readOne(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession();) {
            return session.get(Product.class, id);
        }
    }

    public static void update(int id, String name, double price) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession();) {

            transaction = session.beginTransaction();

            Product managed = session.get(Product.class, id);
            managed.setName(name);
            managed.setPrice(price);
            transaction.commit();
        } catch ( Exception e ) {
            System.out.println(e);
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
        }
    }

    public static void delete(int id) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession();) {
            transaction = session.beginTransaction();
            Product managed = session.get(Product.class, id);
            session.remove(managed);
            transaction.commit();
        } catch ( Exception e ) {
            System.out.println(e);
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
        }
    }
}
