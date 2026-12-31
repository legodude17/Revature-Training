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
            
            // Find employee where id = 4
            int eId = 4;
            hql = "FROM Employee WHERE id = :eId";
            query = session.createQuery(hql, Employee.class);
            query.setParameter("eId", eId);
            Employee employee = query.uniqueResult();
            System.out.println("Employee by Id 4: " + employee);
            
            // Find employee where id = 11 and salary = 90,000
            eId = 11;
            double eSalary = 90000.00;
            hql = "FROM Employee WHERE id = :eId AND salary = :eSalary";
            query = session.createQuery(hql, Employee.class);
            query.setParameter("eId", eId);
            query.setParameter("eSalary", eSalary);
            employee = query.uniqueResult();
            System.out.println("Employee by id 11 and salary 90,000: " + employee);
        } finally {
            HibernateUtil.shutdown();
        }
    }
}
