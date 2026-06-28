package org.example.service;

import org.example.entity.Order;
import org.example.entity.Product;
import org.example.entity.User;
import org.example.utility.SessionFactoryUtil;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.SessionEventSettings;

import java.util.ArrayList;
import java.util.List;

public class OrderService {
    private final SessionFactory factory = SessionFactoryUtil.getSessionFactory();

    /*
    =================================
          PLACE AN ORDER
    =================================
     */
    public boolean placeOrder(int userId, List<Integer> productIds){
        Session session= factory.openSession();
        Transaction transaction=null;
        try{
            transaction= session.beginTransaction();
            User user = session.get(User.class, userId);
            if(user==null){
                System.out.println("Error!!!!!User is not found!!");
                return false;
            }
            Order order=new Order();
            order.setOrderName("ORD-" + System.currentTimeMillis());
            order.setOrderStatus("Pending");
            order.setUser(user);
           List<Product>orderProducts=new ArrayList<>();
           double totalBills=0;
           for(Integer pId:productIds){
              Product product = session.get(Product.class,pId);
              if(product==null){
                  throw new RuntimeException("Product "+product.getId()+" does not exist");
              }
              if(product.getStockQuantity()<=0){
               throw new RuntimeException("Product "+product.getName()+" out of stock");
              }
              product.setStockQuantity(product.getStockQuantity()-1);
              totalBills +=product.getPrice();
               orderProducts.add(product);
           }
            order.setProducts(orderProducts); // Many-to-Many mapping mapping trigger karega
            order.setTotalAmount(totalBills);
            session.persist(order);

            transaction.commit();
            System.out.println(" Order Placed Successfully! Total Bill: ₹" + totalBills);
            return true;
        }catch(Exception e){
            if (transaction != null) {
                transaction.rollback();
            }
            System.out.println(" Transaction Failed & Rolled Back: " + e.getMessage());
            return false;
        }finally {
            session.close();
        }
    }
    /*
        =================================
            GET AN ORDER BY USERID
        =================================
         */
    public List<Order> getOrdersByUserId(int userId) {
        Session session = factory.openSession();
        List<Order> userOrders = null;
        try {
            userOrders = session.createQuery(
                            "SELECT DISTINCT o FROM Order o JOIN FETCH o.products WHERE o.user.id = :uid", Order.class)
                    .setParameter("uid", userId)
                    .list();
        } catch (Exception e) {
            System.out.println(" Error fetching user orders: " + e.getMessage());
        } finally {
            session.close();
        }
        return userOrders;
    }
    /*
        =================================
              GET ALL ORDER
        =================================
         */
    public List<Order> getAllOrders() {
        Session session = factory.openSession();
        List<Order> allOrders = null;
        try {
            allOrders = session.createQuery(
                            "SELECT DISTINCT o FROM Order o JOIN FETCH o.user JOIN FETCH o.products", Order.class)
                    .list();
        } catch (Exception e) {
            System.out.println(" Error fetching all orders: " + e.getMessage());
        } finally {
            session.close();
        }
        return allOrders;
    }
    /*
    =================================
          UPDATE AN ORDER
    =================================
     */
    public boolean updateOrderStatus(int orderId, String newStatus) {
        Session session = SessionFactoryUtil.getSessionFactory().openSession();
        Transaction transaction = null;

        try {
            transaction = session.beginTransaction();

            Order order = session.get(Order.class, orderId);
            if (order == null) {
                System.out.println(" Order ID " + orderId + " not found!");
                return false;
            }

            // Status update (e.g., PENDING -> SHIPPED -> DELIVERED)
            order.setOrderStatus(newStatus);

            transaction.commit();
            System.out.println("Order Status Updated to: " + newStatus);
            return true;

        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.out.println(" Error updating order status: " + e.getMessage());
            return false;
        } finally {
            session.close();
        }
    }
    /*
    =================================
          CANCEL AN ORDER
    =================================
     */
    public boolean cancelOrder(int orderId) {
        Session session = factory.openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            Order order = session.get(Order.class, orderId);

            if (order == null) {
                System.out.println("Order doesn't Exist!");
                return false;
            }
            if (order.getOrderStatus().equalsIgnoreCase("DELIVERED") || order.getOrderStatus().equalsIgnoreCase("CANCELLED")) {
                System.out.println("You cannot make changes to an order that has already been delivered or cancelled");
                return false;
            }

            order.setOrderStatus("CANCELLED");
            for (Product p : order.getProducts()) {
                p.setStockQuantity(p.getStockQuantity() + 1);
            }

            transaction.commit();
            System.out.println("The order was cancelled and the item's inventory was restored.");
            return true;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            System.out.println(" Cancellation failed: " + e.getMessage());
            return false;
        } finally {
            session.close();
        }
    }
}
