package org.example.server.dao;
import org.example.shared.model.Voucher;
import org.example.server.config.DatabaseConfig;
import java.sql.*;
import java.util.*;
public class VoucherDAO {
    public List<Voucher> findAll() throws SQLException {
        List<Voucher> list=new ArrayList<>();
        try(Connection c=DatabaseConfig.getConnection();ResultSet rs=c.createStatement().executeQuery("SELECT * FROM vouchers ORDER BY id DESC")){
            while(rs.next()) list.add(map(rs));
        } return list;
    }
    public List<Voucher> findActiveRedeemable() throws SQLException {
        // Voucher con hieu luc va co the doi bang diem (pointsCost > 0)
        List<Voucher> list=new ArrayList<>();
        try(Connection c=DatabaseConfig.getConnection();ResultSet rs=c.createStatement().executeQuery(
            "SELECT * FROM vouchers WHERE active=TRUE AND points_cost>0 AND (expiry_date IS NULL OR expiry_date>=CURDATE()) ORDER BY points_cost")){
            while(rs.next()) list.add(map(rs));
        } return list;
    }
    public Voucher findByCode(String code) throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement("SELECT * FROM vouchers WHERE code=?")){
            ps.setString(1,code); ResultSet rs=ps.executeQuery(); if(rs.next()) return map(rs);
        } return null;
    }
    public void insert(Voucher v) throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(
            "INSERT INTO vouchers(code,type,value,min_order_amount,points_cost,expiry_date,usage_limit,active)VALUES(?,?,?,?,?,?,?,?)",
            Statement.RETURN_GENERATED_KEYS)){
            ps.setString(1,v.getCode());ps.setString(2,v.getType());ps.setBigDecimal(3,v.getValue());
            ps.setBigDecimal(4,v.getMinOrderAmount());ps.setInt(5,v.getPointsCost());
            ps.setObject(6,v.getExpiryDate());ps.setInt(7,v.getUsageLimit());ps.setBoolean(8,v.isActive());
            ps.executeUpdate(); ResultSet k=ps.getGeneratedKeys(); if(k.next()) v.setId(k.getInt(1));
        }
    }
    public void update(Voucher v) throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(
            "UPDATE vouchers SET type=?,value=?,min_order_amount=?,points_cost=?,expiry_date=?,usage_limit=?,active=? WHERE id=?")){
            ps.setString(1,v.getType());ps.setBigDecimal(2,v.getValue());ps.setBigDecimal(3,v.getMinOrderAmount());
            ps.setInt(4,v.getPointsCost());ps.setObject(5,v.getExpiryDate());ps.setInt(6,v.getUsageLimit());
            ps.setBoolean(7,v.isActive());ps.setInt(8,v.getId());ps.executeUpdate();
        }
    }
    public void incrementUsedCount(int voucherId) throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement("UPDATE vouchers SET used_count=used_count+1 WHERE id=?")){
            ps.setInt(1,voucherId);ps.executeUpdate();
        }
    }
    public void delete(int id) throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement("UPDATE vouchers SET active=FALSE WHERE id=?")){ps.setInt(1,id);ps.executeUpdate();}
    }
    private Voucher map(ResultSet rs) throws SQLException {
        Voucher v=new Voucher();
        v.setId(rs.getInt("id")); v.setCode(rs.getString("code")); v.setType(rs.getString("type"));
        v.setValue(rs.getBigDecimal("value")); v.setMinOrderAmount(rs.getBigDecimal("min_order_amount"));
        v.setPointsCost(rs.getInt("points_cost"));
        java.sql.Date ed=rs.getDate("expiry_date"); if(ed!=null) v.setExpiryDate(ed.toLocalDate());
        v.setUsageLimit(rs.getInt("usage_limit")); v.setUsedCount(rs.getInt("used_count")); v.setActive(rs.getBoolean("active"));
        return v;
    }
}
