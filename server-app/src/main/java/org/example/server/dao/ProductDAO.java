package org.example.server.dao;
import org.example.shared.dto.SearchFilter;
import org.example.shared.model.Product;
import org.example.server.config.DatabaseConfig;
import java.sql.*;
import java.util.*;
public class ProductDAO {
    public List<Product> search(SearchFilter f) throws SQLException {
        StringBuilder sb=new StringBuilder("SELECT * FROM products WHERE active=TRUE");
        List<Object> p=new ArrayList<>();
        if(f.getKeyword()!=null&&!f.getKeyword().isBlank()){sb.append(" AND (name LIKE ? OR category LIKE ?)");p.add("%"+f.getKeyword()+"%");p.add("%"+f.getKeyword()+"%");}
        String sort=switch(f.getSortBy()==null?"":f.getSortBy()){case "name"->"name";case "price"->"price";case "quantity"->"quantity";default->"id";};
        sb.append(" ORDER BY ").append(sort).append(" ").append("DESC".equals(f.getSortDir())?"DESC":"ASC");
        sb.append(" LIMIT ? OFFSET ?"); p.add(f.getPageSize()); p.add((f.getPage()-1)*f.getPageSize());
        List<Product> list=new ArrayList<>();
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(sb.toString())){
            for(int i=0;i<p.size();i++) ps.setObject(i+1,p.get(i));
            ResultSet rs=ps.executeQuery(); while(rs.next()) list.add(map(rs));
        } return list;
    }
    public List<Product> findAll() throws SQLException {
        List<Product> list=new ArrayList<>();
        try(Connection c=DatabaseConfig.getConnection();ResultSet rs=c.createStatement().executeQuery("SELECT * FROM products WHERE active=TRUE ORDER BY name")){
            while(rs.next()) list.add(map(rs));
        } return list;
    }
    public List<Product> findLowStock() throws SQLException {
        // San pham co ton kho <= nguong canh bao
        List<Product> list=new ArrayList<>();
        try(Connection c=DatabaseConfig.getConnection();ResultSet rs=c.createStatement().executeQuery(
                "SELECT * FROM products WHERE active=TRUE AND quantity<=low_stock_threshold ORDER BY quantity ASC")){
            while(rs.next()) list.add(map(rs));
        } return list;
    }
    public Product findById(int id) throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement("SELECT * FROM products WHERE id=?")){
            ps.setInt(1,id); ResultSet rs=ps.executeQuery(); if(rs.next()) return map(rs);
        } return null;
    }
    public void insert(Product p) throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(
                "INSERT INTO products(name,category,price,quantity,description,active,low_stock_threshold)VALUES(?,?,?,?,?,?,?)",Statement.RETURN_GENERATED_KEYS)){
            ps.setString(1,p.getName());ps.setString(2,p.getCategory());ps.setBigDecimal(3,p.getPrice());ps.setInt(4,p.getQuantity());
            ps.setString(5,p.getDescription());ps.setBoolean(6,p.isActive());ps.setInt(7,p.getLowStockThreshold()>0?p.getLowStockThreshold():5);
            ps.executeUpdate(); ResultSet k=ps.getGeneratedKeys(); if(k.next()) p.setId(k.getInt(1));
        }
    }
    public void update(Product p) throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement("UPDATE products SET name=?,category=?,price=?,quantity=?,description=? WHERE id=?")){
            ps.setString(1,p.getName());ps.setString(2,p.getCategory());ps.setBigDecimal(3,p.getPrice());ps.setInt(4,p.getQuantity());ps.setString(5,p.getDescription());ps.setInt(6,p.getId());ps.executeUpdate();
        }
    }
    public void updateLowStockThreshold(int productId,int threshold) throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement("UPDATE products SET low_stock_threshold=? WHERE id=?")){
            ps.setInt(1,threshold);ps.setInt(2,productId);ps.executeUpdate();
        }
    }
    public void delete(int id) throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement("UPDATE products SET active=FALSE WHERE id=?")){ps.setInt(1,id);ps.executeUpdate();}
    }
    public int countAll() throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();ResultSet rs=c.createStatement().executeQuery("SELECT COUNT(*) FROM products WHERE active=TRUE")){if(rs.next())return rs.getInt(1);} return 0;
    }
    private Product map(ResultSet rs) throws SQLException {
        Product p=new Product();p.setId(rs.getInt("id"));p.setName(rs.getString("name"));p.setCategory(rs.getString("category"));
        p.setPrice(rs.getBigDecimal("price"));p.setQuantity(rs.getInt("quantity"));p.setDescription(rs.getString("description"));p.setActive(rs.getBoolean("active"));
        p.setLowStockThreshold(rs.getInt("low_stock_threshold"));return p;
    }
}
