package org.example.server.dao;
import org.example.shared.model.*;
import org.example.server.config.DatabaseConfig;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;
public class StockTransactionDAO {

    // Tao phieu nhap/xuat trong transaction, cap nhat ton kho dong thoi
    public void insertWithTransaction(StockTransaction txn) throws SQLException {
        Connection conn=DatabaseConfig.getConnection();
        try{
            conn.setAutoCommit(false);
            try(PreparedStatement ps=conn.prepareStatement(
                "INSERT INTO stock_transactions(created_by,type,supplier,reason,created_at,total_value,note) VALUES(?,?,?,?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS)){
                ps.setInt(1,txn.getCreatedByUserId()); ps.setString(2,txn.getType());
                ps.setString(3,txn.getSupplier()); ps.setString(4,txn.getReason());
                ps.setTimestamp(5,Timestamp.valueOf(LocalDateTime.now()));
                ps.setBigDecimal(6,txn.getTotalValue()); ps.setString(7,txn.getNote());
                ps.executeUpdate(); ResultSet k=ps.getGeneratedKeys(); if(k.next()) txn.setId(k.getInt(1));
            }
            boolean isImport = "IMPORT".equals(txn.getType());
            for(StockTransactionItem item: txn.getItems()){
                item.setTransactionId(txn.getId());

                if(isImport){
                    // Nhap kho: cong them so luong
                    try(PreparedStatement ps=conn.prepareStatement("UPDATE products SET quantity=quantity+? WHERE id=?")){
                        ps.setInt(1,item.getQuantity()); ps.setInt(2,item.getProductId()); ps.executeUpdate();
                    }
                } else {
                    // Xuat kho: tru so luong, kiem tra du hang
                    try(PreparedStatement ps=conn.prepareStatement(
                        "UPDATE products SET quantity=quantity-? WHERE id=? AND quantity>=?")){
                        ps.setInt(1,item.getQuantity()); ps.setInt(2,item.getProductId()); ps.setInt(3,item.getQuantity());
                        if(ps.executeUpdate()==0){
                            conn.rollback();
                            throw new SQLException("Khong du ton kho de xuat: "+item.getProductName());
                        }
                    }
                }

                try(PreparedStatement ps=conn.prepareStatement(
                    "INSERT INTO stock_transaction_items(transaction_id,product_id,quantity,unit_price,subtotal) VALUES(?,?,?,?,?)")){
                    ps.setInt(1,item.getTransactionId()); ps.setInt(2,item.getProductId());
                    ps.setInt(3,item.getQuantity()); ps.setBigDecimal(4,item.getUnitPrice()); ps.setBigDecimal(5,item.getSubtotal());
                    ps.executeUpdate();
                }
            }
            conn.commit();
        }catch(SQLException e){conn.rollback();throw e;}
        finally{conn.setAutoCommit(true);conn.close();}
    }

    public List<StockTransaction> search(String type, int page, int pageSize) throws SQLException {
        StringBuilder sb=new StringBuilder("SELECT * FROM stock_transactions WHERE 1=1");
        List<Object> params=new ArrayList<>();
        if(type!=null && !type.isBlank()){ sb.append(" AND type=?"); params.add(type); }
        sb.append(" ORDER BY created_at DESC LIMIT ? OFFSET ?");
        params.add(pageSize); params.add((page-1)*pageSize);

        List<StockTransaction> list=new ArrayList<>();
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(sb.toString())){
            for(int i=0;i<params.size();i++) ps.setObject(i+1,params.get(i));
            ResultSet rs=ps.executeQuery(); while(rs.next()) list.add(mapTxn(rs));
        } return list;
    }

    public StockTransaction findById(int id) throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement("SELECT * FROM stock_transactions WHERE id=?")){
            ps.setInt(1,id); ResultSet rs=ps.executeQuery();
            if(rs.next()){ StockTransaction t=mapTxn(rs); t.setItems(findItems(id)); return t; }
        } return null;
    }

    public List<StockTransactionItem> findItems(int transactionId) throws SQLException {
        List<StockTransactionItem> list=new ArrayList<>();
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(
            "SELECT sti.*, p.name AS product_name FROM stock_transaction_items sti JOIN products p ON sti.product_id=p.id WHERE sti.transaction_id=?")){
            ps.setInt(1,transactionId); ResultSet rs=ps.executeQuery();
            while(rs.next()){
                StockTransactionItem it=new StockTransactionItem();
                it.setId(rs.getInt("id")); it.setTransactionId(transactionId); it.setProductId(rs.getInt("product_id"));
                it.setProductName(rs.getString("product_name")); it.setQuantity(rs.getInt("quantity"));
                it.setUnitPrice(rs.getBigDecimal("unit_price")); it.setSubtotal(rs.getBigDecimal("subtotal"));
                list.add(it);
            }
        } return list;
    }

    private StockTransaction mapTxn(ResultSet rs) throws SQLException {
        StockTransaction t=new StockTransaction();
        t.setId(rs.getInt("id")); t.setCreatedByUserId(rs.getInt("created_by")); t.setType(rs.getString("type"));
        t.setSupplier(rs.getString("supplier")); t.setReason(rs.getString("reason"));
        Timestamp ts=rs.getTimestamp("created_at"); if(ts!=null) t.setCreatedAt(ts.toLocalDateTime());
        t.setTotalValue(rs.getBigDecimal("total_value")); t.setNote(rs.getString("note"));
        return t;
    }
}
