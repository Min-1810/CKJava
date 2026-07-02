package org.example.server.config;
import org.example.server.security.PasswordUtil;
import java.sql.*;
public class DatabaseConfig {
    private static final String URL="jdbc:mysql://localhost:3306/sales_mini?useSSL=false&serverTimezone=Asia/Ho_Chi_Minh&allowPublicKeyRetrieval=true";
    private static final String USER="root", PASSWORD="18102006";
    public static Connection getConnection() throws SQLException { return DriverManager.getConnection(URL,USER,PASSWORD); }

    public static void initSchema(){
        String[] ddl={
                "CREATE TABLE IF NOT EXISTS users(id INT AUTO_INCREMENT PRIMARY KEY,username VARCHAR(50) UNIQUE NOT NULL,password_hash VARCHAR(255) NOT NULL,role ENUM('ADMIN','USER') NOT NULL DEFAULT 'USER',active BOOLEAN NOT NULL DEFAULT TRUE,failed_attempts INT NOT NULL DEFAULT 0,full_name VARCHAR(150),phone VARCHAR(20),email VARCHAR(100),address TEXT,hourly_rate DECIMAL(15,2) DEFAULT 0,hire_date DATE)",
                "CREATE TABLE IF NOT EXISTS products(id INT AUTO_INCREMENT PRIMARY KEY,name VARCHAR(200) NOT NULL,category VARCHAR(100),price DECIMAL(15,2) NOT NULL,quantity INT NOT NULL DEFAULT 0,description TEXT,active BOOLEAN NOT NULL DEFAULT TRUE,low_stock_threshold INT NOT NULL DEFAULT 5)",
                "CREATE TABLE IF NOT EXISTS customers(id INT AUTO_INCREMENT PRIMARY KEY,name VARCHAR(200) NOT NULL,phone VARCHAR(20),email VARCHAR(100),address TEXT,active BOOLEAN NOT NULL DEFAULT TRUE,loyalty_points INT NOT NULL DEFAULT 0)",
                "CREATE TABLE IF NOT EXISTS orders(id INT AUTO_INCREMENT PRIMARY KEY,customer_id INT,created_by INT,created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,status ENUM('PENDING','COMPLETED','CANCELLED') NOT NULL DEFAULT 'PENDING',sub_amount DECIMAL(15,2) NOT NULL DEFAULT 0,discount_amount DECIMAL(15,2) NOT NULL DEFAULT 0,total_amount DECIMAL(15,2) NOT NULL DEFAULT 0,voucher_code VARCHAR(50),points_earned INT NOT NULL DEFAULT 0,note TEXT,FOREIGN KEY(customer_id) REFERENCES customers(id),FOREIGN KEY(created_by) REFERENCES users(id))",
                "CREATE TABLE IF NOT EXISTS order_items(id INT AUTO_INCREMENT PRIMARY KEY,order_id INT NOT NULL,product_id INT NOT NULL,quantity INT NOT NULL,unit_price DECIMAL(15,2) NOT NULL,subtotal DECIMAL(15,2) NOT NULL,FOREIGN KEY(order_id) REFERENCES orders(id) ON DELETE CASCADE,FOREIGN KEY(product_id) REFERENCES products(id))",
                "CREATE TABLE IF NOT EXISTS attendance(id INT AUTO_INCREMENT PRIMARY KEY,user_id INT NOT NULL,work_date DATE NOT NULL,check_in DATETIME,check_out DATETIME,total_hours DECIMAL(6,2) DEFAULT 0,note TEXT,FOREIGN KEY(user_id) REFERENCES users(id),UNIQUE KEY uniq_user_date(user_id,work_date))",
                "CREATE TABLE IF NOT EXISTS payroll(id INT AUTO_INCREMENT PRIMARY KEY,user_id INT NOT NULL,month INT NOT NULL,year INT NOT NULL,total_hours DECIMAL(8,2) NOT NULL DEFAULT 0,hourly_rate DECIMAL(15,2) NOT NULL DEFAULT 0,total_salary DECIMAL(15,2) NOT NULL DEFAULT 0,status ENUM('DRAFT','PAID') NOT NULL DEFAULT 'DRAFT',calculated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,FOREIGN KEY(user_id) REFERENCES users(id),UNIQUE KEY uniq_user_month(user_id,month,year))",
                "CREATE TABLE IF NOT EXISTS stock_transactions(id INT AUTO_INCREMENT PRIMARY KEY,created_by INT NOT NULL,type ENUM('IMPORT','EXPORT') NOT NULL,supplier VARCHAR(200),reason VARCHAR(255),created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,total_value DECIMAL(15,2) NOT NULL DEFAULT 0,note TEXT,FOREIGN KEY(created_by) REFERENCES users(id))",
                "CREATE TABLE IF NOT EXISTS stock_transaction_items(id INT AUTO_INCREMENT PRIMARY KEY,transaction_id INT NOT NULL,product_id INT NOT NULL,quantity INT NOT NULL,unit_price DECIMAL(15,2) NOT NULL,subtotal DECIMAL(15,2) NOT NULL,FOREIGN KEY(transaction_id) REFERENCES stock_transactions(id) ON DELETE CASCADE,FOREIGN KEY(product_id) REFERENCES products(id))",
                "CREATE TABLE IF NOT EXISTS stock_checks(id INT AUTO_INCREMENT PRIMARY KEY,created_by INT NOT NULL,checked_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,status ENUM('DRAFT','COMPLETED') NOT NULL DEFAULT 'DRAFT',note TEXT,FOREIGN KEY(created_by) REFERENCES users(id))",
                "CREATE TABLE IF NOT EXISTS stock_check_items(id INT AUTO_INCREMENT PRIMARY KEY,check_id INT NOT NULL,product_id INT NOT NULL,system_quantity INT NOT NULL,actual_quantity INT NOT NULL,difference INT NOT NULL,FOREIGN KEY(check_id) REFERENCES stock_checks(id) ON DELETE CASCADE,FOREIGN KEY(product_id) REFERENCES products(id))",
                "CREATE TABLE IF NOT EXISTS vouchers(id INT AUTO_INCREMENT PRIMARY KEY,code VARCHAR(50) UNIQUE NOT NULL,type ENUM('PERCENT','AMOUNT') NOT NULL,value DECIMAL(15,2) NOT NULL,min_order_amount DECIMAL(15,2) NOT NULL DEFAULT 0,points_cost INT NOT NULL DEFAULT 0,expiry_date DATE,usage_limit INT NOT NULL DEFAULT 0,used_count INT NOT NULL DEFAULT 0,active BOOLEAN NOT NULL DEFAULT TRUE)",
                "CREATE TABLE IF NOT EXISTS point_redemptions(id INT AUTO_INCREMENT PRIMARY KEY,customer_id INT NOT NULL,voucher_id INT NOT NULL,points_used INT NOT NULL,redeemed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,FOREIGN KEY(customer_id) REFERENCES customers(id),FOREIGN KEY(voucher_id) REFERENCES vouchers(id))"
        };
        try(Connection conn=getConnection()){
            for(String sql:ddl) conn.createStatement().execute(sql);
            ResultSet rs=conn.createStatement().executeQuery("SELECT COUNT(*) FROM users WHERE username=\'admin\'");
            rs.next();
            if(rs.getInt(1)==0){
                conn.createStatement().execute("INSERT INTO users(username,password_hash,role,full_name) VALUES(\'admin\',\'"+PasswordUtil.hash("admin123")+"\',\'ADMIN\',\'Quan tri vien\')");
                System.out.println("[DB] Default admin created: admin / admin123");
            }
            System.out.println("[DB] Schema OK");
        }catch(SQLException e){System.err.println("[DB] Error: "+e.getMessage());}
    }
}
