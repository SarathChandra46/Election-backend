package com.klef.example;

import java.util.*;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query; 

public class Student {
    public static void main(String[] args) {

        System.out.println("Hello World!");

        // Create SessionFactory
        SessionFactory factory = new Configuration()
                .configure("hibernate.cfg.xml")
                .buildSessionFactory();

        // Open Session
        Session session = factory.openSession();
        session.beginTransaction();
        //Random random = new Random();
        //rando
        //Student s =session.find(Student.class, 101);
        //System.out.println("Details:"+s);
        
        Query<Student> q = session.createQuery("select registerno,name from Student where marks > 50",Student.class);
        
        List<Student> studentList = q.list();
          
        for(Student s : studentList)
        {
         System.out.println(s);
        }
        // Begin Transaction
        

        // Commit Transaction
        session.getTransaction().commit();

        // Close resources
        session.close();
        factory.close();
    }
}
