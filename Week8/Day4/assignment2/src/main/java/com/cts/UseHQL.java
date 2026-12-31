package com.cts;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.query.Query;

import com.cts.persistence.HibernateUtil;

public class UseHQL {
    public static void main(String[] args) {
        try (Session session = HibernateUtil.getSessionFactory().openSession();) {
            String hql = "FROM Employee";
            Query<Employee> query = session.createQuery(hql, Employee.class);
            List<Employee> employees = query.list();
            System.out.println("All Employees:");
            for (Employee emp : employees) {
                System.out.println(emp);
            }
            
            hql = "FROM Employee WHERE salary > 40000";
            query = session.createQuery(hql, Employee.class);
            System.out.println("Employees with salary > 40000:");
            for (Employee emp : employees) {
                System.out.println(emp);
            }
            
            hql = "FROM Employee WHERE firstName = 'Rahul'";
            query = session.createQuery(hql, Employee.class);
            Employee employee = query.uniqueResult();
            System.out.println("Employee with first name Rahul: " + employee);

            hql = "FROM Employee ORDER BY salary desc";
            query = session.createQuery(hql, Employee.class);
            System.out.println("Employees with salary > 40000:");
            for (Employee emp : employees) {
                System.out.println(emp);
            }

            hql = "SELECT min(salary), max(salary), avg(salary) FROM Employee";
            Object[] result = session.createQuery(hql, Object[].class).getSingleResult();
            System.out.println("Min: " + result[0] + " | Max: " + result[1] + " | Average: " + result[2]);
        } finally {
            HibernateUtil.shutdown();
        }
    }
}
