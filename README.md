 E-Commerce Marketplace Project (Core Java & Hibernate)

A Console-based E-Commerce Marketplace application developed using **Java**, **Hibernate Core ORM**, and **MySQL Database**. This project demonstrates a layered architecture handling separate business workflows for both **Admin** and **Customer** roles.

---

 Key Features

 ### Admin Panel
* **Product Inventory Management:** Allows the admin to insert new products, adjust market prices, and update stock quantities.
* **Customer Registry Logging:** Provides complete visibility into registered system users directly from the console database.
* **Cascading Record Deletion:** Authorized to remove outdated profiles or products. Configured with database-level `ON DELETE CASCADE` constraints to automatically clear linked transactional data without integrity violations.
* **Order Status Tracking:** Enables the admin to modify order stages (e.g., changing status from *PENDING* to *SHIPPED* or *DELIVERED*).

###  Customer Panel
* **Authentication & Identity Verification:** Secure customer account registration and login processing enforced with explicit Email Uniqueness constraints.
* **Real-time Product Catalog Browsing:** Provides an active view of catalog items along with their live unit prices and available inventory stock status.
* **Atomic Multi-Item Ordering:** Allows users to purchase multiple items simultaneously by processing a comma-separated string of product IDs (e.g., inputting `1,2,4`).
* **Order Cancellation with Inventory Rollback:** Customers can cancel an order, automatically updating the status to *CANCELLED* and executing an inventory adjustment to return the product quantities back to the stock logs.

---

## Technology Stack

* **Language:** Java (JDK 17)
* **Framework / ORM:** Hibernate Core (6.x)
* **Database Engine:** MySQL Server
* **Project Management Dependency:** Apache Maven

---

##  System Architecture (Layered Pattern)

The codebase follows a clean, decoupled architectural pattern divided into specialized functional layers:
1. **Entities Layer:** `User.java`, `Product.java`, and `Order.java` mapped directly to relational database tables using Hibernate annotations.
2. **Services Layer:** Contains core transactional business operations such as `placeOrder`, `cancelOrder`, and `registerUser` etc.
3. **Utility Layer:** Powered by `SessionFactoryUtil.java` to handle application-wide initialization and resource-efficient closure of the Hibernate connection lifecycle.
4. **Main Presentation Controller:** Located in `Main.java`, driving the interactive Command Line Interface (CLI) input loop routing.

###  Core Engineering Problem-Solving & Patches
* **Foolproof Input Sanitization:** Fixed terminal line execution errors causing `NumberFormatException` during whitespace inputs by globally integrating defensive `.trim()` validation mechanisms.
* **Mitigation of LazyInitializationException:** Resolved Hibernate lazy-loading errors when accessing multi-table history logs outside active session boundaries by upgrading standard queries to use explicit **HQL JOIN FETCH** graphs.
* **Programmatic ACID Rollover:** Protected database state integrity from invalid processing (e.g., out-of-stock items) by handling validation checks inside try-catch transaction boundaries wrapped in standard `transaction.rollback()` protocols.

---

##  Relational Database Schema Design (DDL)

Execute the following structural script on your MySQL local server instance before compiling the application context:

```sql
CREATE DATABASE Ecommerce_db;
USE Ecommerce_db;

CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    user_name VARCHAR(225) NOT NULL,
    user_email VARCHAR(225) UNIQUE NOT NULL,
    user_role VARCHAR(225) NOT NULL
);

CREATE TABLE products (
    product_id INT AUTO_INCREMENT PRIMARY KEY,
    product_name VARCHAR(225) NOT NULL,
    product_price DOUBLE NOT NULL,
    stock_quantity INT NOT NULL
);

CREATE TABLE orders (
    order_id INT AUTO_INCREMENT PRIMARY KEY,
    order_name VARCHAR(225) NOT NULL,
    total_amount DOUBLE NOT NULL,
    order_status VARCHAR(50) NOT NULL,
    user_id INT,
    CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE order_products (
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    PRIMARY KEY (order_id, product_id),
    CONSTRAINT fk_junction_order FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE,
    CONSTRAINT fk_junction_product FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE
);