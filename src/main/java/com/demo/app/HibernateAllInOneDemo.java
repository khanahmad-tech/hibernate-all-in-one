package com.demo.app;

import com.demo.entity.*;
import com.demo.util.HibernateUtil;
import org.hibernate.*;

public class HibernateAllInOneDemo {

    public static void main(String[] args) {

        SessionFactory factory = HibernateUtil.getFactory();

        // ===== CASCADE SAVE =====
        Session s1 = factory.openSession();
        Transaction tx1 = s1.beginTransaction();

        Department dept = new Department();
        dept.setName("IT");

        Employee e1 = new Employee();
        e1.setName("Ahmad");
        e1.setDepartment(dept);

        Employee e2 = new Employee();
        e2.setName("Adnan");
        e2.setDepartment(dept);

        dept.getEmployees().add(e1);
        dept.getEmployees().add(e2);

        // Only saving parent -> children auto saved
        s1.save(dept);
        tx1.commit();
        s1.close();

        int id = dept.getId();

        // ===== FIRST LEVEL CACHE =====
        Session s2 = factory.openSession();
        Department d1 = s2.get(Department.class, id); // DB hit
        Department d2 = s2.get(Department.class, id); // Cache hit
        s2.close();

        // ===== SECOND LEVEL CACHE =====
        Session s3 = factory.openSession();
        Department d3 = s3.get(Department.class, id); // 2nd level cache
        s3.close();

        // ===== LAZY LOADING =====
        Session s4 = factory.openSession();
        Department d4 = s4.get(Department.class, id);
        System.out.println("Employees = " + d4.getEmployees().size());
        s4.close();

        // ===== DIRTY CHECKING =====
        Session s5 = factory.openSession();
        Transaction tx5 = s5.beginTransaction();
        Department d5 = s5.get(Department.class, id);
        d5.setName("IT-UPDATED"); // no update query
        tx5.commit(); // Hibernate auto fires UPDATE
        s5.close();

        // ===== OPTIMISTIC LOCKING =====
        Session s6 = factory.openSession();
        Transaction tx6 = s6.beginTransaction();
        Department d6 = s6.get(Department.class, id);
        System.out.println("Old Version = " + d6.getVersion());
        d6.setName("IT-OPTIMISTIC");
        tx6.commit();
        s6.close();

        // ===== PESSIMISTIC LOCKING =====
        Session s7 = factory.openSession();
        Transaction tx7 = s7.beginTransaction();
        Department locked =
            s7.get(Department.class, id, LockMode.PESSIMISTIC_WRITE);
        locked.setName("IT-PESSIMISTIC");
        tx7.commit();
        s7.close();

        // ===== DELETE WITH CASCADE =====
        Session s8 = factory.openSession();
        Transaction tx8 = s8.beginTransaction();
        Department d8 = s8.get(Department.class, id);
        s8.delete(d8); // employees auto deleted
        tx8.commit();
        s8.close();

        factory.close();
    }
}
