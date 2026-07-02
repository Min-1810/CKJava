package org.example.server.dao;
import org.example.shared.model.User;
import org.example.server.config.DatabaseConfig;
import java.math.BigDecimal;
import java.sql.*;
import java.sql.Date;
import java.util.*;
public class UserDAO {
    public User findByUsername(String username) throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement("SELECT * FROM users WHERE username=?")){
            ps.setString(1,username); ResultSet rs=ps.executeQuery(); if(rs.next()) return map(rs);
        } return null;
    }
    public User findById(int id) throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement("SELECT * FROM users WHERE id=?")){
            ps.setInt(1,id); ResultSet rs=ps.executeQuery(); if(rs.next()) return map(rs);
        } return null;
    }
    public List<User> findAll() throws SQLException {
        List<User> list=new ArrayList<>();
        try(Connection c=DatabaseConfig.getConnection();ResultSet rs=c.createStatement().executeQuery("SELECT * FROM users ORDER BY id")){
            while(rs.next()) list.add(map(rs));
        } return list;
    }
    public List<User> findAllStaff() throws SQLException {
        // Lay tat ca nhan vien (role=USER) dang active - dung cho cham cong/luong
        List<User> list=new ArrayList<>();
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement("SELECT * FROM users WHERE role='USER' AND active=TRUE ORDER BY full_name")){
            ResultSet rs=ps.executeQuery(); while(rs.next()) list.add(map(rs));
        } return list;
    }
    public void insert(User u) throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(
                "INSERT INTO users(username,password_hash,role,active,full_name,phone,email,address,hourly_rate,hire_date)VALUES(?,?,?,?,?,?,?,?,?,?)",Statement.RETURN_GENERATED_KEYS)){
            ps.setString(1,u.getUsername());ps.setString(2,u.getPasswordHash());ps.setString(3,u.getRole());ps.setBoolean(4,u.isActive());
            ps.setString(5,u.getFullName());ps.setString(6,u.getPhone());ps.setString(7,u.getEmail());ps.setString(8,u.getAddress());
            ps.setBigDecimal(9,u.getHourlyRate()!=null?u.getHourlyRate():BigDecimal.ZERO);
            ps.setObject(10,u.getHireDate());
            ps.executeUpdate(); ResultSet k=ps.getGeneratedKeys(); if(k.next()) u.setId(k.getInt(1));
        }
    }
    public void update(User u) throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(
                "UPDATE users SET username=?,role=?,active=?,full_name=?,phone=?,email=?,address=?,hourly_rate=? WHERE id=?")){
            ps.setString(1,u.getUsername());ps.setString(2,u.getRole());ps.setBoolean(3,u.isActive());
            ps.setString(4,u.getFullName());ps.setString(5,u.getPhone());ps.setString(6,u.getEmail());ps.setString(7,u.getAddress());
            ps.setBigDecimal(8,u.getHourlyRate()!=null?u.getHourlyRate():BigDecimal.ZERO);
            ps.setInt(9,u.getId());ps.executeUpdate();
        }
    }
    // Cho phep user thuong tu sua thong tin ca nhan (khong duoc doi role/active)
    public void updateOwnProfile(User u) throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(
                "UPDATE users SET full_name=?,phone=?,email=?,address=? WHERE id=?")){
            ps.setString(1,u.getFullName());ps.setString(2,u.getPhone());ps.setString(3,u.getEmail());ps.setString(4,u.getAddress());
            ps.setInt(5,u.getId());ps.executeUpdate();
        }
    }
    public void updatePassword(int id,String hash) throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement("UPDATE users SET password_hash=? WHERE id=?")){
            ps.setString(1,hash);ps.setInt(2,id);ps.executeUpdate();
        }
    }
    public void incrementFailed(String u) throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement("UPDATE users SET failed_attempts=failed_attempts+1 WHERE username=?")){ps.setString(1,u);ps.executeUpdate();}
    }
    public void lockAccount(String u) throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement("UPDATE users SET active=FALSE WHERE username=?")){ps.setString(1,u);ps.executeUpdate();}
    }
    public void resetFailed(String u) throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement("UPDATE users SET failed_attempts=0 WHERE username=?")){ps.setString(1,u);ps.executeUpdate();}
    }
    public void delete(int id) throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement("UPDATE users SET active=FALSE WHERE id=?")){ps.setInt(1,id);ps.executeUpdate();}
    }
    private User map(ResultSet rs) throws SQLException {
        User u=new User(); u.setId(rs.getInt("id")); u.setUsername(rs.getString("username")); u.setPasswordHash(rs.getString("password_hash"));
        u.setRole(rs.getString("role")); u.setActive(rs.getBoolean("active")); u.setFailedLoginAttempts(rs.getInt("failed_attempts"));
        u.setFullName(rs.getString("full_name")); u.setPhone(rs.getString("phone")); u.setEmail(rs.getString("email")); u.setAddress(rs.getString("address"));
        u.setHourlyRate(rs.getBigDecimal("hourly_rate"));
        Date hd=rs.getDate("hire_date"); if(hd!=null) u.setHireDate(hd.toLocalDate());
        return u;
    }
}
