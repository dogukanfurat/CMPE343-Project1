# CMPE 343 – Project 1

## Group Number
Group 22

## Group Members
- Doğukan Fırat (`@dogukanfurat`) – 20221701091
- Ramazan Enes Şimşek (`@spagettisosu`) – 20221701038
- Yağmur Çalkan (`@yagmurclkn-hub`) – 20221701111
- Zeynep Ece Yıldırım (`@zeyeceyildirim-dev`) – 20231701017

## Project Description
This project is an e-commerce application written in Java and using a MySQL database. This application allows you to simulate a versatile online store where customers can list, browse, and purchase products, sellers can check and update product inventory, and administrators can manage users and sellers, and monitor statistics.

## What the Application Contains and What Has Been Done

### Products
- 45 sample products are listed, organized into 3 main categories.
- Supports searching for products by name.
- Allows sorting product lists by price, average rating, or name in ascending and descending order.

### Cart, Checkout & Purchase History
- Instantly calculates the cart total using the formula `subtotal + VAT + shipping − coupon`.
- A shipping fee of 50 TL is applied to all orders, but shipping is free for purchases of 500 TL and above.
- Processes cash-on-delivery orders within a single database operation and cancels the order in case of price changes.
- Keeps detailed records of past orders for registered customers.

### Coupons & Ratings
- Customers who make purchases of 150 TL or more will receive a one-time coupon offering a discount of 5-20% (up to a maximum of 200 TL) or a fixed discount of 25-100 TL.
- Check and apply coupons during the payment process.
- Collects product reviews (between 1 and 5) from verified customers and calculates the average product rating.

### Seller Panel
- Allows only verified sellers to add, update, and remove their own products.
- Provides verified sellers with their own product history and statistics.

### Admin Panel
- Enables administrators to review and approve or reject seller applications.
- Provides read-only views of all products in the catalog and registered user information.
- All statistics within the system, such as total user count or overall revenue, are displayed in detail.

### Account Settings & Undo
- Allows users to update their account settings.
- The `undo_log` table allows users to restore their account settings.
- Enables administrators to undo their previous seller approval or rejection decisions.

### Security & Authentication
- PBKDF2 is used to hash all user passwords and store them in the database.
- Prevents SQL injection by executing every SQL query through `PreparedStatement`.

## Required Setup
- **Java Development Kit (JDK):** Tested with JDK 25, compiles with 17+
- **Database:** MySQL Server 8.0+. MariaDB is not supported
- **Dependencies:** `mysql-connector-j` JAR file (included in `lib/`)
- **Shell Environment:** Bash (Linux/macOS or Git Bash / WSL on Windows) to run the helper scripts in `scripts/`

## Step-by-Step Instructions to Run

### Step 1 – **Clone the repository.**

```bash
git clone https://github.com/dogukanfurat/CMPE343-Project1.git
cd CMPE343-Project1
```

### Step 2 - **Ensure the MySQL service is running:**

Before creating the database or launching the application, verify that your local MySQL server is active (otherwise, the application will fail to connect and exit immediately upon startup).
   - **Windows:** Press `Win + R`, type `services.msc`, press Enter, locate **`MySQL80`** in the list, and make sure its status is **`Running`** (if not, right-click it and select **Start**).
   - **Linux / macOS:** Check the service status via terminal (`sudo systemctl status mysql` or `brew services list`) and start it if needed.

### Step 3 - **Create the database and user (one-time setup):** 

Log in to MySQL as `root` (`mysql -u root -p`) and run the following SQL statements, which create the empty `cmpe343_proj1` database along with a dedicated `myuser` account and grant it full permissions so the Java application can connect and manage tables without using the `root` user:

```sql
CREATE USER IF NOT EXISTS 'myuser'@'localhost' IDENTIFIED BY '1234';
CREATE DATABASE IF NOT EXISTS cmpe343_proj1 CHARACTER SET utf8mb4 COLLATE utf8mb4_turkish_ci;
GRANT ALL PRIVILEGES ON cmpe343_proj1.* TO 'myuser'@'localhost';
FLUSH PRIVILEGES;
```

### Step 4 - **Load the database tables and seed data:**

Run the database initialization script to create the schema (`sql/schema.sql`) and populate the initial 45 products and default users (`sql/seed.sql`):

   ```bash
   ./scripts/setup-db.sh
   ```

When the setup succeeds, the terminal prints `Database is ready.`. Note that this script drops and creates all tables from scratch, so any existing data in cmpe343_proj1 will be erased.

### Step 5 - **Compile the project:**
   Run the build script to compile all Java source files with the MySQL connector JAR:

   ```bash
   ./scripts/build.sh
   ```

### Step 6 - **Run the application**

   ```bash
   ./scripts/run.sh
   ```

### Step 7 - **Log in with the default test accounts**

-	Customer Account: cust / cust
-	Seller Account: sell / sell
-	Admin Account: admin / admin
