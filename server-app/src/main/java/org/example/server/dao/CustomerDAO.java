package org.example.server.dao;
import org.example.shared.dto.SearchFilter;
import org.example.shared.model.Customer;
import org.example.server.config.DatabaseConfig;
import java.sql.*;
import java.util.*;
public class CustomerDAO {
    public List<Customer> search(SearchFilter f) throws SQLException {
        StringBuilder sb=new StringBuilder("SELECT * FROM customers WHERE active=TRUE");
        List<Object> p=new ArrayList<>();
        if(f.getKeyword()!=null&&!f.getKeyword().isBlank()){sb.append(" AND (name LIKE ? OR phone LIKE ? OR email LIKE ?)");String k="%"+f.getKeyword()+"%";p.add(k);p.add(k);p.add(k);}
        sb.append(" ORDER BY name ASC LIMIT ? OFFSET ?"); p.add(f.getPageSize()); p.add((f.getPage()-1)*f.getPageSize());
        List<Customer> list=new ArrayList<>();
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(sb.toString())){
            for(int i=0;i<p.size();i++) ps.setObject(i+1,p.get(i));
            ResultSet rs=ps.executeQuery(); while(rs.next()) list.add(map(rs));
        } return list;
    }
    public List<Customer> findAll() throws SQLException {
        List<Customer> list=new ArrayList<>();
        try(Connection c=DatabaseConfig.getConnection();ResultSet rs=c.createStatement().executeQuery("SELECT * FROM customers WHERE active=TRUE ORDER BY name")){
            while(rs.next()) list.add(map(rs));
        } return list;
    }
    public Customer findById(int id) throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement("SELECT * FROM customers WHERE id=?")){
            ps.setInt(1,id); ResultSet rs=ps.executeQuery(); if(rs.next()) return map(rs);
        } return null;
    }
    public void insert(Customer cust) throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(
                "INSERT INTO customers(name,phone,email,address,active,loyalty_points)VALUES(?,?,?,?,?,0)",Statement.RETURN_GENERATED_KEYS)){
            ps.setString(1,cust.getName());ps.setString(2,cust.getPhone());ps.setString(3,cust.getEmail());ps.setString(4,cust.getAddress());ps.setBoolean(5,cust.isActive());
            ps.executeUpdate(); ResultSet k=ps.getGeneratedKeys(); if(k.next()) cust.setId(k.getInt(1));
        }
    }
    public void update(Customer cust) throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement("UPDATE customers SET name=?,phone=?,email=?,address=? WHERE id=?")){
            ps.setString(1,cust.getName());ps.setString(2,cust.getPhone());ps.setString(3,cust.getEmail());ps.setString(4,cust.getAddress());ps.setInt(5,cust.getId());ps.executeUpdate();
        }
    }
    // Cong them diem tich luy - dung khi don hang COMPLETED
    public void addPoints(int customerId,int points) throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement("UPDATE customers SET loyalty_points=loyalty_points+? WHERE id=?")){
            ps.setInt(1,points);ps.setInt(2,customerId);ps.executeUpdate();
        }
    }
    // Tru diem khi doi voucher - tra ve false neu khong du diem (atomic check)
    public boolean deductPoints(int customerId,int points) throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(
                "UPDATE customers SET loyalty_points=loyalty_points-? WHERE id=? AND loyalty_points>=?")){
            ps.setInt(1,points);ps.setInt(2,customerId);ps.setInt(3,points);
            return ps.executeUpdate()>0;
        }
    }
    public void delete(int id) throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement("UPDATE customers SET active=FALSE WHERE id=?")){ps.setInt(1,id);ps.executeUpdate();}
    }
    private Customer map(ResultSet rs) throws SQLException {
        Customer c=new Customer();c.setId(rs.getInt("id"));c.setName(rs.getString("name"));c.setPhone(rs.getString("phone"));c.setEmail(rs.getString("email"));c.setAddress(rs.getString("address"));c.setActive(rs.getBoolean("active"));
        c.setLoyaltyPoints(rs.getInt("loyalty_points"));
        return c;
    }
}
