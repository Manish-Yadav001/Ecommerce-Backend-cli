package org.example;

import org.example.entity.Order;
import org.example.entity.Product;
import org.example.entity.User;
import org.example.service.OrderService;
import org.example.service.ProductService;
import org.example.service.UserService;
import org.example.utility.SessionFactoryUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final int adminPin = 9999;
    private static final UserService userService = new UserService();
    private static final ProductService productService = new ProductService();
    private static final OrderService orderService = new OrderService();
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=== WELCOME TO E-COMMERCE CONSOLE APP ===");

        while (true) {
            System.out.println("\n1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Choose an option: ");

            String choice = sc.nextLine();
            switch (choice) {
                case "1":
                    registerMenu();
                    break;
                case "2":
                    loginMenu();
                    break;
                case "3":
                    System.out.println("Shutting down system. Goodbye!");
                    SessionFactoryUtil.shutdown();
                    System.exit(0);
                default:
                    System.out.println(" Invalid option! Try again.");
            }
        }
    }

    // ==========================================
    // AUTHENTICATION FLOWS
    // ==========================================
    private static void registerMenu() {
        System.out.println("\n--- USER REGISTRATION ---");
        System.out.print("Enter Full Name: ");
        String name = sc.nextLine();
        System.out.print("Enter Email: ");
        String email = sc.nextLine();
        System.out.print("Enter Role (ADMIN / CUSTOMER): ");
        String role = sc.nextLine().toUpperCase();

        if (!role.equals("ADMIN") && !role.equals("CUSTOMER")) {
            System.out.println(" Error: Invalid Role! Must be ADMIN or CUSTOMER.");
            return;
        }

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setRole(role);

        userService.registerUser(user);
    }

    private static void loginMenu() {
        System.out.println("\n--- LOGIN ---");
        System.out.print("Enter Email: ");
        String email = sc.nextLine();

        User user = userService.getUserByEmail(email);

        if (user == null) {
            System.out.println(" Account not found with this email!");
            return;
        }

        System.out.println("\n Login Success! Welcome, " + user.getName());

        // Role-Based Routing
        if (user.getRole().equalsIgnoreCase("ADMIN")) {
            showAdminPanel();
        } else if (user.getRole().equalsIgnoreCase("CUSTOMER")) {
            showCustomerPanel(user.getId());
        }
    }

    // ==========================================
    // ADMIN PANEL MENU
    // ==========================================
    private static void showAdminPanel() {
        System.out.print("Enter the Admin Pin :");
        int pin = sc.nextInt();
        sc.nextLine();
        if (pin != adminPin) {
            System.out.println("ERROR !!!!!!!!!! Incorrect Pin !!!!!!!!!!!");
            return;
        }
        while (true) {
            System.out.println("\n--- ADMIN DASHBOARD ---");
            System.out.println("1. Add New Product");
            System.out.println("2. View All Products");
            System.out.println("3. View All Orders");
            System.out.println("4. Update Order Status");
            System.out.println("5. View All Customers");
            System.out.println("6. Update Product Price & Stock ");
            System.out.println("7. Remove a Customer");
            System.out.println("8. Remove a Product");
            System.out.println("9. Logout");
            System.out.print("Choose an admin action: ");
            String choice = sc.nextLine();
            switch (choice) {
                case "1":
                    System.out.print("Enter Product Name: ");
                    String pName = sc.nextLine();
                    System.out.print("Enter Product Price: ");
                    double price = Double.parseDouble(sc.nextLine());
                    System.out.print("Enter Stock Quantity: ");
                    int stock = Integer.parseInt(sc.nextLine());

                    Product product = new Product();
                    product.setName(pName);
                    product.setPrice(price);
                    product.setStockQuantity(stock);

                    productService.addProduct(product);
                    break;

                case "2":
                    List<Product> products = productService.getAllProducts();
                    if (products == null || products.isEmpty()) {
                        System.out.println("No products available in inventory.");
                    } else {
                        System.out.println("\n--- INVENTORY LIST ---");
                        for (Product p : products) {
                            System.out.println("ID: " + p.getId() + " | " + p.getName() + " | Price: ₹" + p.getPrice() + " | Stock: " + p.getStockQuantity());
                        }
                    }
                    break;

                case "3":
                    List<Order> allOrders = orderService.getAllOrders();
                    if (allOrders == null || allOrders.isEmpty()) {
                        System.out.println("No orders placed yet.");
                    } else {
                        System.out.println("\n--- ALL CUSTOMER ORDERS ---");
                        for (Order o : allOrders) {
                            System.out.println("Order ID: " + o.getId() + " | Customer: " + o.getUser().getName() + " | Amount: ₹" + o.getTotalAmount() + " | Status: " + o.getOrderStatus());
                        }
                    }
                    break;

                case "4":
                    System.out.print("Enter Order ID to update: ");
                    int oId = Integer.parseInt(sc.nextLine());
                    System.out.print("Enter New Status (e.g., SHIPPED, DELIVERED): ");
                    String status = sc.nextLine().toUpperCase();

                    orderService.updateOrderStatus(oId, status);
                    break;

                case "5":
                    List<User> customers = userService.getAllUsers();
                    if (customers == null || customers.isEmpty()) {
                        System.out.println("Customer doesn't Exist.");
                    } else {
                        System.out.println("\n--- REGISTERED CUSTOMERS ---");
                        for (User u : customers) {
                            System.out.println("ID: " + u.getId() + " | Name: " + u.getName() + " | Email: " + u.getEmail());
                        }
                    }
                    break;

                case "6":
                    System.out.print("Enter Product ID to update: ");
                    int updatePId = Integer.parseInt(sc.nextLine().trim());
                    System.out.print("Enter New Price: ");
                    double newPrice = Double.parseDouble(sc.nextLine().trim());
                    System.out.print("Enter New Stock Quantity: ");
                    int newStock = Integer.parseInt(sc.nextLine().trim());

                    productService.updateProductInventory(updatePId, newPrice, newStock);
                    break;

                case "7":
                    System.out.print("Enter Customer User ID to remove: ");
                    int uId = Integer.parseInt(sc.nextLine().trim());
                    userService.deleteUser(uId);
                    break;

                case "8":
                    System.out.print("Enter Product ID to remove from inventory: ");
                    int pId = Integer.parseInt(sc.nextLine().trim());
                    productService.deleteProduct(pId);
                    break;

                case "9":
                    System.out.println("Logging out from Admin Panel...");
                    return;

                default:
                    System.out.println(" Invalid Choice!");
            }
        }
    }

    // ==========================================
    //  CUSTOMER PANEL MENU
    // ==========================================
    private static void showCustomerPanel(int userId) {
        while (true) {
            System.out.println("\n--- CUSTOMER MARKETPLACE ---");
            System.out.println("1. View Products Catalog");
            System.out.println("2. Place a New Order");
            System.out.println("3. View My Order History");
            System.out.println("4. Cancel an Order ");
            System.out.println("5. Logout");
            System.out.print("Choose a customer action: ");

            String choice = sc.nextLine();
            switch (choice) {
                case "1":
                    List<Product> items = productService.getAllProducts();
                    if (items == null || items.isEmpty()) {
                        System.out.println("No products available to show.");
                    } else {
                        System.out.println("\n--- PRODUCT CATALOG ---");
                        for (Product p : items) {
                            System.out.println("ID: " + p.getId() + " | " + p.getName() + " | Price: ₹" + p.getPrice() + " [Stock: " + p.getStockQuantity() + "]");
                        }
                    }
                    break;

                case "2":
                    System.out.print("Enter product IDs you want to buy : ");
                    String input = sc.nextLine();
                    if (input.trim().isEmpty()) {
                        System.out.println(" Order cancelled: No products selected.");
                        break;
                    }

                    String[] tokens = input.split(",");
                    List<Integer> productIds = new ArrayList<>();
                    try {
                        for (String t : tokens) {
                            productIds.add(Integer.parseInt(t.trim()));
                        }
                        orderService.placeOrder(userId, productIds);
                    } catch (NumberFormatException nfe) {
                        System.out.println(" Invalid Input Format! Enter numbers only.");
                    }
                    break;

                case "3":
                    List<Order> myOrders = orderService.getOrdersByUserId(userId);
                    if (myOrders == null || myOrders.isEmpty()) {
                        System.out.println("You haven't placed any orders yet.");
                    } else {
                        System.out.println("\n--- YOUR ORDER HISTORY ---");
                        for (Order o : myOrders) {
                            System.out.print("Order ID: " + o.getId() + " | Total Amount: ₹" + o.getTotalAmount() + " | Status: " + o.getOrderStatus() + " | Items: ");
                            for (Product p : o.getProducts()) {
                                System.out.print("[" + p.getName() + "] ");
                            }
                            System.out.println();
                        }
                    }
                    break;

                case "4":
                    System.out.print("Enter Order ID you want to cancel: ");
                    int cancelOId = Integer.parseInt(sc.nextLine().trim());
                    orderService.cancelOrder(cancelOId);
                    break;

                case "5":
                    System.out.println("Logging out from Customer Panel...");
                    return;

                default:
                    System.out.println(" Invalid Choice!");
            }
        }
    }
}
