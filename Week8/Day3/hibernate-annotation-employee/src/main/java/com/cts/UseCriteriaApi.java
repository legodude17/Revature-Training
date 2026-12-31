package com.cts;

import java.util.List;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.hibernate.Session;

import com.cts.persistence.HibernateUtil;

public class UseCriteriaApi {
    public static void main(String[] args) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            /*
             * ------------------
             * Example 1
             * ------------------
             */

            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<Employee> cq = cb.createQuery(Employee.class);

            Root<Employee> root = cq.from(Employee.class);
            cq.select(root);

            List<Employee> emps = session.createQuery(cq).getResultList();

            System.out.println();
            emps.stream().forEach(System.out::println);
            System.out.println();

            /*
             * ------------------
             * Example 2 - Pagination
             * ------------------
             */
            CriteriaQuery<Employee> cq1 = cb.createQuery(Employee.class);
            root = cq1.from(Employee.class);
            cq1.select(root);

            List<Employee> emps1 = session.createQuery(cq1)
                    .setFirstResult(2)
                    .setMaxResults(5)
                    .getResultList();

            System.out.println();
            emps1.stream().forEach(System.out::println);
            System.out.println();

            /*
             * ------------------
             * Example 3 - Sort employees based on salary
             * ------------------
             */
            CriteriaQuery<Employee> cq2 = cb.createQuery(Employee.class);
            root = cq2.from(Employee.class);
            cq2.select(root).orderBy(cb.asc(root.get("salary")));

            List<Employee> emps2 = session.createQuery(cq2).getResultList();

            System.out.println();
            System.out.println("Sorted by salary: ");
            emps2.stream().forEach(System.out::println);
            System.out.println();

            /*
             * ------------------
             * Example 4 - First name from employee only (Projection)
             * ------------------
             */
            // createQuery = The result class
            CriteriaQuery<String> cq3 = cb.createQuery(String.class);

            // Root = What entity class are we querying?
            Root<Employee> root3 = cq3.from(Employee.class);

            cq3.select(root3.get("firstName"));

            List<String> emp_names = session.createQuery(cq3).getResultList();

            System.out.println();
            System.out.println("Employee First Names: ");
            emp_names.stream().forEach(System.out::println);
            System.out.println();
            /*
             * ------------------
             * Example 5 - All salaries greater than 90,000
             * ------------------
             */

            // We're returning an employee class
            CriteriaQuery<Employee> cq4 = cb.createQuery(Employee.class);

            // Querying from the Employee class
            Root<Employee> root4 = cq4.from(Employee.class);

            Predicate condition = cb.gt(root4.get("salary"), 90000);
            cq4.select(root4).where(condition);

            List<Employee> emps_salary = session.createQuery(cq4).getResultList();

            System.out.println();
            System.out.println("Employees with Salary > $90,000: ");
            emps_salary.stream().forEach(System.out::println);
            System.out.println();
        } finally {
            HibernateUtil.shutdown();
        }
    }
}
