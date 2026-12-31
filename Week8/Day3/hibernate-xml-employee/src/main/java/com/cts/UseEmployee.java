package com.cts;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;

import com.cts.persistence.HibernateUtil;

public class UseEmployee {
    public static void main(String[] args) {
        // createEmployee();
        // getAllEmployees();
        // getByEmployeeId(2);
        updateEmployeeById(3);
        deleteEmployeeById(5);
        getAllEmployees();
    }

    public static void createEmployee() {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession();) {

            transaction = session.beginTransaction();

            Employee emp = new Employee("First Name", "Last Name", 90000.00);

            session.persist(emp);

            transaction.commit();

            System.out.println("Employee inserted successfully");
        } catch ( Exception e ) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
        }
    }

    public static List<Employee> getAllEmployees() {
        List<Employee> employees = new ArrayList<>();
        try (Session session = HibernateUtil.getSessionFactory().openSession();) {
            // HQL Query
            employees = session.createQuery("FROM Employee", Employee.class).list();
            for (final Employee e : employees) {
                System.out.println(e);
            }
        }
        return employees;
    }

    public static Employee getByEmployeeId(int id) {
        
        Employee employee = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession();) {
            employee = session.get(Employee.class, id);
            System.out.println(employee);
        }
        return employee;
    }

    public static void updateEmployeeById(int id) {
        Transaction transaction = null;
        
        try (Session session = HibernateUtil.getSessionFactory().openSession();) {
            transaction = session.beginTransaction();
            Employee emp = session.get(Employee.class, id);
            emp.setFirstName("New First Name");
            emp.setLastName("New Last Name");
            emp.setSalary(20000);

            transaction.commit();

            System.out.println("Employee updated successfully");
        } catch ( Exception e ) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
        }
    }

    public static void deleteEmployeeById(int id) {
        Transaction transaction = null;
        
        try (Session session = HibernateUtil.getSessionFactory().openSession();) {
            transaction = session.beginTransaction();
            
            Employee emp = session.get(Employee.class, id);
            session.remove(emp);

            transaction.commit();

            System.out.println("Employee updated successfully");
        } catch ( Exception e ) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
        }
    }
}