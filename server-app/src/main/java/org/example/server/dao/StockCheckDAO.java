package org.example.server.dao;
import org.example.shared.model.*;
import org.example.server.config.DatabaseConfig;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;
public class StockCheckDAO {

    // Tao phieu kiem ke moi voi snapshot ton kho he thong hien tai
    public StockCheck createDraft(int createdByUserId) throws SQLException {
        Connection conn=DatabaseConfig.getConnection();
        StockCheck check=new StockCheck();
        try{
            conn.setAutoCommit(false);
            try(PreparedStatement ps=conn.prepareStatement(
                "INSERT INTO stock_checks(created_by,checked_at,status) VALUES(?,?,'DRAFT')",
                Statement.RETURN_GENERATED_KEYS)){
                ps.setInt(1,createdByUserId); ps.setTimestamp(2,Timestamp.valueOf(LocalDateTime.now()));
                ps.executeUpdate(); ResultSet k=ps.getGeneratedKeys(); if(k.next()) check.setId(k.getInt(1));
            }
            // Snapshot toan bo san pham active vao stock_check_items, actual=system luc dau
            try(PreparedStatement ps=conn.prepareStatement(
                "INSERT INTO stock_check_items(check_id,product_id,system_quantity,actual_quantity,difference) " +
                "SELECT ?, id, quantity, quantity, 0 FROM products WHERE active=TRUE")){
                ps.setInt(1,check.getId()); ps.executeUpdate();
            }
            conn.commit();
        }catch(SQLException e){conn.rollback();throw e;}
        finally{conn.setAutoCommit(true);conn.close();}
        return findById(check.getId());
    }

    // Cap nhat so luong thuc te dem duoc cho 1 dong
    public void updateActualQuantity(int itemId,int actualQuantity) throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(
            "UPDATE stock_check_items SET actual_quantity=?, difference=actual_quantity-system_quantity WHERE id=?")){
            ps.setInt(1,actualQuantity); ps.setInt(2,itemId); ps.executeUpdate();
        }
    }

    // Hoan tat kiem ke: dong bo ton kho he thong theo so luong thuc te
    public void complete(int checkId) throws SQLException {
        Connection conn=DatabaseConfig.getConnection();
        try{
            conn.setAutoCommit(false);
            List<StockCheckItem> items = findItems(checkId, conn);
            for(StockCheckItem item: items){
                if(item.getDifference()!=0){
                    try(PreparedStatement ps=conn.prepareStatement("UPDATE products SET quantity=? WHERE id=?")){
                        ps.setInt(1,item.getActualQuantity()); ps.setInt(2,item.getProductId()); ps.executeUpdate();
                    }
                }
            }
            try(PreparedStatement ps=conn.prepareStatement("UPDATE stock_checks SET status='COMPLETED' WHERE id=?")){
                ps.setInt(1,checkId); ps.executeUpdate();
            }
            conn.commit();
        }catch(SQLException e){conn.rollback();throw e;}
        finally{conn.setAutoCommit(true);conn.close();}
    }

    public StockCheck findById(int id) throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement("SELECT * FROM stock_checks WHERE id=?")){
            ps.setInt(1,id); ResultSet rs=ps.executeQuery();
            if(rs.next()){ StockCheck sc=map(rs); sc.setItems(findItems(id, c)); return sc; }
        } return null;
    }

    public List<StockCheck> findAll() throws SQLException {
        List<StockCheck> list=new ArrayList<>();
        try(Connection c=DatabaseConfig.getConnection();ResultSet rs=c.createStatement().executeQuery("SELECT * FROM stock_checks ORDER BY checked_at DESC")){
            while(rs.next()) list.add(map(rs));
        } return list;
    }

    public List<StockCheckItem> findItems(int checkId) throws SQLException {
        try(Connection c=DatabaseConfig.getConnection()){ return findItems(checkId, c); }
    }

    private List<StockCheckItem> findItems(int checkId, Connection conn) throws SQLException {
        List<StockCheckItem> list=new ArrayList<>();
        try(PreparedStatement ps=conn.prepareStatement(
            "SELECT sci.*, p.name AS product_name FROM stock_check_items sci JOIN products p ON sci.product_id=p.id WHERE sci.check_id=?")){
            ps.setInt(1,checkId); ResultSet rs=ps.executeQuery();
            while(rs.next()){
                StockCheckItem it=new StockCheckItem();
                it.setId(rs.getInt("id")); it.setCheckId(checkId); it.setProductId(rs.getInt("product_id"));
                it.setProductName(rs.getString("product_name")); it.setSystemQuantity(rs.getInt("system_quantity"));
                it.setActualQuantity(rs.getInt("actual_quantity"));
                list.add(it);
            }
        } return list;
    }

    private StockCheck map(ResultSet rs) throws SQLException {
        StockCheck sc=new StockCheck();
        sc.setId(rs.getInt("id")); sc.setCreatedByUserId(rs.getInt("created_by"));
        Timestamp t=rs.getTimestamp("checked_at"); if(t!=null) sc.setCheckedAt(t.toLocalDateTime());
        sc.setStatus(rs.getString("status")); sc.setNote(rs.getString("note"));
        return sc;
    }
}
