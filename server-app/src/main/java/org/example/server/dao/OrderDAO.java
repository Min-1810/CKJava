package org.example.server.dao;
import org.example.shared.dto.SearchFilter;
import org.example.shared.model.*;
import org.example.server.config.DatabaseConfig;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;
public class OrderDAO {
    // Diem tich luy: 1 diem cho moi 10,000d chi tieu (lam tron xuong)
    private static final BigDecimal POINTS_RATE = BigDecimal.valueOf(10000);

    public void insertWithTransaction(Order order) throws SQLException {
        Connection conn=DatabaseConfig.getConnection();
        try {
            conn.setAutoCommit(false);

            // Tinh diem tich duoc tu tong tien sau giam gia
            int points = order.getTotalAmount().divide(POINTS_RATE, 0, java.math.RoundingMode.DOWN).intValue();
            order.setPointsEarned(points);

            try(PreparedStatement ps=conn.prepareStatement(
                    "INSERT INTO orders(customer_id,created_by,created_at,status,sub_amount,discount_amount,total_amount,voucher_code,points_earned,note)VALUES(?,?,?,?,?,?,?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS)){
                ps.setInt(1,order.getCustomerId());ps.setInt(2,order.getCreatedByUserId());ps.setTimestamp(3,Timestamp.valueOf(LocalDateTime.now()));
                ps.setString(4,"PENDING");ps.setBigDecimal(5,order.getSubAmount());ps.setBigDecimal(6,order.getDiscountAmount());
                ps.setBigDecimal(7,order.getTotalAmount());ps.setString(8,order.getVoucherCode());ps.setInt(9,points);ps.setString(10,order.getNote());
                ps.executeUpdate(); ResultSet k=ps.getGeneratedKeys(); if(k.next()) order.setId(k.getInt(1));
            }
            for(OrderItem item:order.getItems()){
                item.setOrderId(order.getId());
                try(PreparedStatement ps=conn.prepareStatement("UPDATE products SET quantity=quantity-? WHERE id=? AND quantity>=?")){
                    ps.setInt(1,item.getQuantity());ps.setInt(2,item.getProductId());ps.setInt(3,item.getQuantity());
                    if(ps.executeUpdate()==0){conn.rollback();throw new SQLException("Het ton kho: "+item.getProductName());}
                }
                try(PreparedStatement ps=conn.prepareStatement("INSERT INTO order_items(order_id,product_id,quantity,unit_price,subtotal)VALUES(?,?,?,?,?)",Statement.RETURN_GENERATED_KEYS)){
                    ps.setInt(1,item.getOrderId());ps.setInt(2,item.getProductId());ps.setInt(3,item.getQuantity());ps.setBigDecimal(4,item.getUnitPrice());ps.setBigDecimal(5,item.getSubtotal());
                    ps.executeUpdate();
                }
            }
            // Cong diem tich luy cho khach hang ngay khi tao don (khong cho doi COMPLETED)
            if(points>0){
                try(PreparedStatement ps=conn.prepareStatement("UPDATE customers SET loyalty_points=loyalty_points+? WHERE id=?")){
                    ps.setInt(1,points); ps.setInt(2,order.getCustomerId()); ps.executeUpdate();
                }
            }
            // Neu co dung voucher, tang used_count
            if(order.getVoucherCode()!=null && !order.getVoucherCode().isBlank()){
                try(PreparedStatement ps=conn.prepareStatement("UPDATE vouchers SET used_count=used_count+1 WHERE code=?")){
                    ps.setString(1,order.getVoucherCode()); ps.executeUpdate();
                }
            }
            conn.commit();
        } catch(SQLException e){conn.rollback();throw e;} finally{conn.setAutoCommit(true);conn.close();}
    }

    public List<Order> search(SearchFilter f) throws SQLException {
        StringBuilder sb=new StringBuilder("SELECT o.*,c.name AS customer_name FROM orders o LEFT JOIN customers c ON o.customer_id=c.id WHERE 1=1");
        List<Object> p=new ArrayList<>();
        if(f.getStatus()!=null&&!f.getStatus().isBlank()){sb.append(" AND o.status=?");p.add(f.getStatus());}
        if(f.getKeyword()!=null&&!f.getKeyword().isBlank()){sb.append(" AND c.name LIKE ?");p.add("%"+f.getKeyword()+"%");}
        sb.append(" ORDER BY o.created_at DESC LIMIT ? OFFSET ?");p.add(f.getPageSize());p.add((f.getPage()-1)*f.getPageSize());
        List<Order> list=new ArrayList<>();
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(sb.toString())){
            for(int i=0;i<p.size();i++) ps.setObject(i+1,p.get(i));
            ResultSet rs=ps.executeQuery(); while(rs.next()) list.add(mapOrder(rs));
        } return list;
    }
    public Order findById(int id) throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement("SELECT o.*,cu.name AS customer_name FROM orders o LEFT JOIN customers cu ON o.customer_id=cu.id WHERE o.id=?")){
            ps.setInt(1,id); ResultSet rs=ps.executeQuery();
            if(rs.next()){Order o=mapOrder(rs);o.setItems(findItems(id));return o;}
        } return null;
    }
    public List<OrderItem> findItems(int orderId) throws SQLException {
        List<OrderItem> list=new ArrayList<>();
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement("SELECT oi.*,p.name AS product_name FROM order_items oi JOIN products p ON oi.product_id=p.id WHERE oi.order_id=?")){
            ps.setInt(1,orderId); ResultSet rs=ps.executeQuery();
            while(rs.next()){OrderItem it=new OrderItem();it.setId(rs.getInt("id"));it.setOrderId(orderId);it.setProductId(rs.getInt("product_id"));it.setProductName(rs.getString("product_name"));it.setQuantity(rs.getInt("quantity"));it.setUnitPrice(rs.getBigDecimal("unit_price"));it.setSubtotal(rs.getBigDecimal("subtotal"));list.add(it);}
        } return list;
    }
    public void updateStatus(int orderId,String status) throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement("UPDATE orders SET status=? WHERE id=?")){ps.setString(1,status);ps.setInt(2,orderId);ps.executeUpdate();}
    }
    public Object[] getDashboardStats() throws SQLException {
        try(Connection c=DatabaseConfig.getConnection()){
            long tot=0,comp=0; BigDecimal rev=BigDecimal.ZERO; int prod=0,cust=0;
            ResultSet rs=c.createStatement().executeQuery("SELECT COUNT(*) FROM orders");if(rs.next())tot=rs.getLong(1);
            rs=c.createStatement().executeQuery("SELECT COUNT(*),COALESCE(SUM(total_amount),0) FROM orders WHERE status=\'COMPLETED\'");if(rs.next()){comp=rs.getLong(1);rev=rs.getBigDecimal(2);}
            rs=c.createStatement().executeQuery("SELECT COUNT(*) FROM products WHERE active=TRUE");if(rs.next())prod=rs.getInt(1);
            rs=c.createStatement().executeQuery("SELECT COUNT(*) FROM customers WHERE active=TRUE");if(rs.next())cust=rs.getInt(1);
            return new Object[]{tot,comp,rev,prod,cust};
        }
    }
    private Order mapOrder(ResultSet rs) throws SQLException {
        Order o=new Order();o.setId(rs.getInt("id"));o.setCustomerId(rs.getInt("customer_id"));o.setCustomerName(rs.getString("customer_name"));
        o.setCreatedByUserId(rs.getInt("created_by"));o.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        o.setStatus(rs.getString("status"));
        o.setSubAmount(rs.getBigDecimal("sub_amount"));
        o.setDiscountAmount(rs.getBigDecimal("discount_amount"));
        o.setTotalAmount(rs.getBigDecimal("total_amount"));
        o.setVoucherCode(rs.getString("voucher_code"));
        o.setPointsEarned(rs.getInt("points_earned"));
        o.setNote(rs.getString("note"));return o;
    }
}
