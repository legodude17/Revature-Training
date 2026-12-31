package com.cts;

import java.math.BigDecimal;

import com.cts.entity.Employee;
import com.cts.entity.Person;
import com.cts.entity.Student;
import com.cts.util.JPAUtil;

import jakarta.persistence.EntityManager;

public class UseData {
    public static void main(String[] args) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();

        Person person1 = new Person();
        person1.setGender("male");
        person1.setName("John");

        Employee employee1 = new Employee();
        employee1.setSalary(50000.00);
        employee1.setBonus(BigDecimal.valueOf(100.000));
        employee1.setEmail("hi@email.com");
        employee1.setDeptName("IT");
        employee1.setGender("female");
        employee1.setName("Bella");

        Student student1 = new Student();
        student1.setSchoolName("Best School");
        student1.setFee(98765.43F);
        student1.setSectionName("Section 1");
        student1.setName("Rob");
        student1.setGender("male");

        em.getTransaction().begin();
        em.persist(person1);
        em.persist(employee1);
        em.persist(student1);
        em.getTransaction().commit();

        em.close();

        JPAUtil.shutdown();
    }
}