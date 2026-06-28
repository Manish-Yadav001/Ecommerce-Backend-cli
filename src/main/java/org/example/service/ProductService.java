package org.example.service;

import org.example.entity.Product;
import org.example.utility.SessionFactoryUtil;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.List;

public class ProductService {
    private final SessionFactory factory = SessionFactoryUtil.getSessionFactory();

    /*
    =================================
          ADD A PRODUCT
    =================================
     */
    public void addProduct(Product product){
        Session session= factory.openSession();
        Transaction transaction=null;
        try{
            transaction= session.beginTransaction();
            session.persist(product);
            transaction.commit();
            System.out.println(" Product is added Successfully ");
        } catch (Exception e) {
            if(transaction!=null) transaction.rollback();
            System.out.println("Database Error : "+e.getMessage());
        }finally {
            session.close();
        }
    }
    /*
        =================================
              GET ALL PRODUCT
        =================================
         */
    public List<Product> getAllProducts(){
        Session session= factory.openSession();
        List<Product> products=null;
        try{
            products = session.createQuery("FROM Product", Product.class).list();
        } catch (Exception e) {
            System.out.println("Error in Fetching Products :"+e.getMessage());
        }finally {
            session.close();
        }
        return products;
    }
    /*
    =================================
          DELETE A PRODUCT
    =================================
     */
    public boolean deleteProduct(int productId) {
        Session session = factory.openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            Product product = session.get(Product.class, productId);
            if (product == null) {
                System.out.println(" Product ID " + productId + " doesn't Exist!");
                return false;
            }

            session.remove(product);
            transaction.commit();
            System.out.println("Product id deleted Successfully!");
            return true;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            System.out.println(" Error to delete the Product: " + e.getMessage());
            return false;
        } finally {
            session.close();
        }
    }
    /*
    =================================
          UPDATE PRODUCT
    =================================
     */
    public boolean updateProductInventory(int productId, double newPrice, int newStock) {
        Session session = factory.openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            Product product = session.get(Product.class, productId);
            if (product == null) {
                System.out.println("Product ID " + productId + " doesn't exist!");
                return false;
            }

            product.setPrice(newPrice);
            product.setStockQuantity(newStock);

            transaction.commit();
            System.out.println("Product is Updated Successfully ");
            return true;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            System.out.println("ERROR to Update the Product: " + e.getMessage());
            return false;
        } finally {
            session.close();
        }
    }
}
