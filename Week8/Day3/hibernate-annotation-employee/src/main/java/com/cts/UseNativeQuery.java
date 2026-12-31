package com.cts;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.NativeQuery;

import com.cts.persistence.HibernateUtil;


public class UseNativeQuery {

    public static void main(String[] args) {
        insertEmployee();
        getAllEmployees();
        HibernateUtil.shutdown();
    }

    private static void insertEmployee() {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            String sql = "INSERT INTO EMPLOYEE1 (firstName, lastName, salary) VALUES ('The Name First', 'The Name Last', 10000)";
            NativeQuery<?> nq = session.createNativeQuery(sql);

            if (nq.executeUpdate() != 1) {
                System.out.println("Failed to update 1 one row!");
            }

            transaction.commit();
        } catch (Exception e) {
            System.out.println(e);
            if (transaction != null) transaction.rollback();
        }
    }

    private static void getAllEmployees() {
        try (Session session = HibernateUtil.getSessionFactory().openSession();) {
            String sql = "SELECT * FROM EMPLOYEE1";             // Fill with your table name
            NativeQuery<Employee> nq = session.createNativeQuery(sql, Employee.class);

            List<Employee> emps = nq.getResultList();

            System.out.println();
            emps.stream().forEach(System.out::println);
            System.out.println();
        }
    }
}
