package com.cts;

import java.util.List;

import javax.persistence.Tuple;

import org.hibernate.Session;
import org.hibernate.query.Query;

import com.cts.persistence.HibernateUtil;

public class UseJPQL {
    public static void main(String[] args) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String jpql = "SELECT e FROM Employee e";
            Query<Employee> query = session.createQuery(jpql, Employee.class);
            List<Employee> employees = query.getResultList();
            System.out.println("All Employees:");
            employees.stream().forEach(System.out::println);

            jpql = "SELECT e FROM Employee e WHERE e.salary BETWEEN 30000 AND 90000";
            query = session.createQuery(jpql, Employee.class);
            employees = query.getResultList();
            System.out.println("Employees with salary between 30,000 and 60,000:");
            employees.stream().forEach(System.out::println);

            jpql = "SELECT e FROM Employee e WHERE e.firstName LIKE 'A%'";
            query = session.createQuery(jpql, Employee.class);
            employees = query.getResultList();
            System.out.println("Employees with name starting with A:");
            employees.stream().forEach(System.out::println);

            jpql = "SELECT COUNT(e) FROM Employee e";
            long result = session.createQuery(jpql, Long.class).getSingleResult();
            System.out.println("Number of employees: " + result);

            jpql = "SELECT e.firstName, e.salary FROM Employee e";
            for (var emp : session.createQuery(jpql, Tuple.class).getResultList()) {
                System.out.println("First name: " + emp.get(0) + " | Salary: " + emp.get(1));
            }
        } finally {
            HibernateUtil.shutdown();
        }
    }
}
