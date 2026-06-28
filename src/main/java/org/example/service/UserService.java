package org.example.service;

import org.example.entity.User;
import org.example.utility.SessionFactoryUtil;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.List;
import java.util.Scanner;

public class UserService {
     SessionFactory factory = SessionFactoryUtil.getSessionFactory();

    public boolean registerUser(User user) {
        User existingUser = getUserByEmail(user.getEmail());
        if (existingUser != null) {
            System.out.println("Error: This email is already registered! Try a different email.");
            return false;
        }

        Session session = factory.openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            session.persist(user);
            transaction.commit();
            System.out.println("User Registered Successfully!");
            return true;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            System.out.println(" Registration Failed: " + e.getMessage());
            return false;
        } finally {
            session.close();
        }
    }
    public User getUserByEmail(String email){
        Session session = factory.openSession();
        User user=null;
        try{
            user=session.createQuery("From User WHERE email =:email",User.class)
                    .setParameter("email",email).uniqueResult();

        } catch (Exception e) {
            System.out.println("Error in Fetching data :"+e.getMessage());
        }finally {
            session.close();
        }
        return user;
    }
    public boolean deleteUser(int userId) {
        Session session = factory.openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            User user = session.get(User.class, userId);
            if (user == null) {
                System.out.println(" User ID " + userId + " doesn't Exist!");
                return false;
            }

            session.remove(user);
            transaction.commit();
            System.out.println(" User deleted Successfully ");
            return true;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            System.out.println("Error to remove the Product: " + e.getMessage());
            return false;
        } finally {
            session.close();
        }
    }
    public List<User> getAllUsers() {
        Session session = factory.openSession();
        List<User> users = null;
        try {
            // HQL se saare users fetch karo jinka role CUSTOMER hai
            users = session.createQuery("FROM User u WHERE u.role = 'CUSTOMER'", User.class).list();
        } catch (Exception e) {
            System.out.println(" Error fetching users: " + e.getMessage());
        } finally {
            session.close();
        }
        return users;
    }
}
