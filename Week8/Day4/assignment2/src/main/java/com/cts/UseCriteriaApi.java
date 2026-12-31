package com.cts;

import java.util.List;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;

import org.hibernate.Session;

import com.cts.persistence.HibernateUtil;

public class UseCriteriaApi {
    public static void main(String[] args) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            CriteriaBuilder cb = session.getCriteriaBuilder();
            /*
             * ------------------
             * Example 1
             * ------------------
             */

            CriteriaQuery<Employee> cq = cb.createQuery(Employee.class);
            Root<Employee> root = cq.from(Employee.class);
            cq.select(root);
            List<Employee> emps = session.createQuery(cq).getResultList();
            System.out.println("All Employees:");
            emps.stream().forEach(System.out::println);
            
            cq = cb.createQuery(Employee.class);
            root = cq.from(Employee.class);
            cq.select(root);
            cq.where(cb.greaterThan(root.get("salary"), 90000));
            emps = session.createQuery(cq).getResultList();
            System.out.println("All employees with salary > 90000:");
            emps.stream().forEach(System.out::println);

            cq = cb.createQuery(Employee.class);
            root = cq.from(Employee.class);
            cq.select(root);
            cq.where(cb.equal(root.get("firstName"), "Priya"));
            emps = session.createQuery(cq).getResultList();
            System.out.println("All employees with first name of Priya:");
            emps.stream().forEach(System.out::println);

            cq = cb.createQuery(Employee.class);
            root = cq.from(Employee.class);
            cq.select(root);
            cq.orderBy(cb.desc(root.get("salary")));
            emps = session.createQuery(cq).getResultList();
            System.out.println("All employees sorted by salary:");
            emps.stream().forEach(System.out::println);

            var cqAvg = cb.createQuery(Double.class);
            root = cqAvg.from(Employee.class);
            cqAvg.select(cb.avg(root.get("salary")));
            var result = session.createQuery(cqAvg).getSingleResult();
            System.out.println("Average salary: " + result);
        } finally {
            HibernateUtil.shutdown();
        }
    }
}
