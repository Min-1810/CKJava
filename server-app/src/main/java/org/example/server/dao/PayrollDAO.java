package org.example.server.dao;

import org.example.shared.model.Payroll;
import org.example.server.config.DatabaseConfig;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;
public class PayrollDAO {

    // Tinh va luu bang luong cho 1 nhan vien trong 1 thang
    // Dung INSERT...ON DUPLICATE KEY de tinh lai neu da ton tai (truoc khi PAID)
    public Payroll calculate(int userId, int month, int year, double totalHours, BigDecimal hourlyRate) throws SQLException {
        BigDecimal total = hourlyRate.multiply(BigDecimal.valueOf(totalHours));
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(
            "INSERT INTO payroll(user_id,month,year,total_hours,hourly_rate,total_salary,status,calculated_at) " +
            "VALUES(?,?,?,?,?,?,'DRAFT',?) " +
            "ON DUPLICATE KEY UPDATE total_hours=VALUES(total_hours), hourly_rate=VALUES(hourly_rate), " +
            "total_salary=VALUES(total_salary), calculated_at=VALUES(calculated_at)",
            Statement.RETURN_GENERATED_KEYS)){
            ps.setInt(1,userId); ps.setInt(2,month); ps.setInt(3,year);
            ps.setDouble(4,totalHours); ps.setBigDecimal(5,hourlyRate); ps.setBigDecimal(6,total);
            ps.setTimestamp(7,Timestamp.valueOf(LocalDateTime.now()));
            ps.executeUpdate();
        }
        return findByUserMonth(userId, month, year);
    }

    public Payroll findByUserMonth(int userId,int month,int year) throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(
            "SELECT p.*, u.username FROM payroll p JOIN users u ON p.user_id=u.id WHERE p.user_id=? AND p.month=? AND p.year=?")){
            ps.setInt(1,userId); ps.setInt(2,month); ps.setInt(3,year);
            ResultSet rs=ps.executeQuery(); if(rs.next()) return map(rs);
        } return null;
    }

    public List<Payroll> findByMonth(int month,int year) throws SQLException {
        List<Payroll> list=new ArrayList<>();
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(
            "SELECT p.*, u.username FROM payroll p JOIN users u ON p.user_id=u.id WHERE p.month=? AND p.year=? ORDER BY u.username")){
            ps.setInt(1,month); ps.setInt(2,year);
            ResultSet rs=ps.executeQuery(); while(rs.next()) list.add(map(rs));
        } return list;
    }

    public List<Payroll> findByUser(int userId) throws SQLException {
        List<Payroll> list=new ArrayList<>();
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(
            "SELECT p.*, u.username FROM payroll p JOIN users u ON p.user_id=u.id WHERE p.user_id=? ORDER BY p.year DESC, p.month DESC")){
            ps.setInt(1,userId);
            ResultSet rs=ps.executeQuery(); while(rs.next()) list.add(map(rs));
        } return list;
    }

    public void markPaid(int payrollId) throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement("UPDATE payroll SET status='PAID' WHERE id=?")){
            ps.setInt(1,payrollId); ps.executeUpdate();
        }
    }

    private Payroll map(ResultSet rs) throws SQLException {
        Payroll p=new Payroll();
        p.setId(rs.getInt("id")); p.setUserId(rs.getInt("user_id")); p.setUsername(rs.getString("username"));
        p.setMonth(rs.getInt("month")); p.setYear(rs.getInt("year"));
        p.setTotalHours(rs.getDouble("total_hours")); p.setHourlyRate(rs.getBigDecimal("hourly_rate"));
        p.setTotalSalary(rs.getBigDecimal("total_salary")); p.setStatus(rs.getString("status"));
        Timestamp t=rs.getTimestamp("calculated_at"); if(t!=null) p.setCalculatedAt(t.toLocalDateTime());
        return p;
    }
}
