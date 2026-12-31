package com.cts;

import java.util.List;

import javax.persistence.Tuple;

import org.hibernate.Session;
import org.hibernate.query.NativeQuery;

import com.cts.persistence.HibernateUtil;


public class UseNativeQuery {

    public static void main(String[] args) {
        try (Session session = HibernateUtil.getSessionFactory().openSession();) {
            String sql = "SELECT * FROM EMPLOYEE1";
            NativeQuery<Employee> nq = session.createNativeQuery(sql, Employee.class);
            List<Employee> emps = nq.getResultList();
            System.out.println("All Employess:");
            emps.stream().forEach(System.out::println);
            
            sql = "SELECT * FROM EMPLOYEE1 WHERE salary BETWEEN 30000 AND 90000";
            nq = session.createNativeQuery(sql, Employee.class);
            emps = nq.getResultList();
            System.out.println("Employees with salary between 30,000 and 90,000:");
            emps.stream().forEach(System.out::println);

            sql = "SELECT * FROM EMPLOYEE1 WHERE firstName LIKE 'A%'";
            nq = session.createNativeQuery(sql, Employee.class);
            emps = nq.getResultList();
            System.out.println("Employees with name starting with A:");
            emps.stream().forEach(System.out::println);

            sql = "SELECT COUNT(*) FROM EMPLOYEE1";
            var result = session.createNativeQuery(sql).getSingleResult();
            System.out.println("Number of employees: " + result);

            sql = "SELECT firstName, salary FROM EMPLOYEE1";
            System.out.println("First name and salary:");
            for (var emp : session.createNativeQuery(sql, Tuple.class).getResultList()) {
                System.out.println("First name: " + emp.get("firstName") + " | Salary: " + emp.get("salary"));
            }
        } finally {
            HibernateUtil.shutdown();
        }
    }
}
