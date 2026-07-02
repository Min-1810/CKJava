package org.example.server.dao;
import org.example.shared.model.Attendance;
import org.example.server.config.DatabaseConfig;
import java.sql.*;
import java.sql.Date;
import java.time.*;
import java.util.*;
public class AttendanceDAO {

    // Check-in: tao ban ghi moi cho ngay hom nay neu chua co
    public Attendance checkIn(int userId) throws SQLException {
        LocalDate today = LocalDate.now();
        try(Connection c=DatabaseConfig.getConnection()){
            // Kiem tra da check-in hom nay chua
            PreparedStatement check=c.prepareStatement("SELECT * FROM attendance WHERE user_id=? AND work_date=?");
            check.setInt(1,userId); check.setDate(2,Date.valueOf(today));
            ResultSet rs=check.executeQuery();
            if(rs.next()){
                if(rs.getTimestamp("check_in")!=null) throw new SQLException("Ban da check-in hom nay roi.");
            }
            PreparedStatement ps=c.prepareStatement(
                "INSERT INTO attendance(user_id,work_date,check_in) VALUES(?,?,?) " +
                "ON DUPLICATE KEY UPDATE check_in=VALUES(check_in)",
                Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1,userId); ps.setDate(2, Date.valueOf(today)); ps.setTimestamp(3,Timestamp.valueOf(LocalDateTime.now()));
            ps.executeUpdate();
            return findTodayByUser(userId);
        }
    }

    // Check-out: cap nhat check_out + tinh total_hours
    public Attendance checkOut(int userId) throws SQLException {
        LocalDate today = LocalDate.now();
        try(Connection c=DatabaseConfig.getConnection()){
            PreparedStatement check=c.prepareStatement("SELECT * FROM attendance WHERE user_id=? AND work_date=?");
            check.setInt(1,userId); check.setDate(2,Date.valueOf(today));
            ResultSet rs=check.executeQuery();
            if(!rs.next() || rs.getTimestamp("check_in")==null) throw new SQLException("Ban chua check-in hom nay.");
            if(rs.getTimestamp("check_out")!=null) throw new SQLException("Ban da check-out hom nay roi.");

            LocalDateTime checkInTime = rs.getTimestamp("check_in").toLocalDateTime();
            LocalDateTime now = LocalDateTime.now();
            double hours = Duration.between(checkInTime, now).toMinutes() / 60.0;

            PreparedStatement ps=c.prepareStatement("UPDATE attendance SET check_out=?, total_hours=? WHERE user_id=? AND work_date=?");
            ps.setTimestamp(1,Timestamp.valueOf(now)); ps.setDouble(2,hours);
            ps.setInt(3,userId); ps.setDate(4,Date.valueOf(today));
            ps.executeUpdate();
            return findTodayByUser(userId);
        }
    }

    public Attendance findTodayByUser(int userId) throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(
            "SELECT a.*, u.username FROM attendance a JOIN users u ON a.user_id=u.id WHERE a.user_id=? AND a.work_date=?")){
            ps.setInt(1,userId); ps.setDate(2,Date.valueOf(LocalDate.now()));
            ResultSet rs=ps.executeQuery(); if(rs.next()) return map(rs);
        } return null;
    }

    public List<Attendance> findByUserAndMonth(int userId,int month,int year) throws SQLException {
        List<Attendance> list=new ArrayList<>();
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(
            "SELECT a.*, u.username FROM attendance a JOIN users u ON a.user_id=u.id " +
            "WHERE a.user_id=? AND MONTH(a.work_date)=? AND YEAR(a.work_date)=? ORDER BY a.work_date")){
            ps.setInt(1,userId); ps.setInt(2,month); ps.setInt(3,year);
            ResultSet rs=ps.executeQuery(); while(rs.next()) list.add(map(rs));
        } return list;
    }

    public List<Attendance> findAllByMonth(int month,int year) throws SQLException {
        List<Attendance> list=new ArrayList<>();
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(
            "SELECT a.*, u.username FROM attendance a JOIN users u ON a.user_id=u.id " +
            "WHERE MONTH(a.work_date)=? AND YEAR(a.work_date)=? ORDER BY a.work_date DESC, u.username")){
            ps.setInt(1,month); ps.setInt(2,year);
            ResultSet rs=ps.executeQuery(); while(rs.next()) list.add(map(rs));
        } return list;
    }

    // Admin sua tay gio cong
    public void adminUpdate(Attendance a) throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(
            "UPDATE attendance SET check_in=?, check_out=?, total_hours=?, note=? WHERE id=?")){
            ps.setTimestamp(1, a.getCheckIn()!=null?Timestamp.valueOf(a.getCheckIn()):null);
            ps.setTimestamp(2, a.getCheckOut()!=null?Timestamp.valueOf(a.getCheckOut()):null);
            ps.setDouble(3, a.getTotalHours());
            ps.setString(4, a.getNote());
            ps.setInt(5, a.getId());
            ps.executeUpdate();
        }
    }

    public double sumHoursByUserMonth(int userId,int month,int year) throws SQLException {
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement ps=c.prepareStatement(
            "SELECT COALESCE(SUM(total_hours),0) FROM attendance WHERE user_id=? AND MONTH(work_date)=? AND YEAR(work_date)=?")){
            ps.setInt(1,userId); ps.setInt(2,month); ps.setInt(3,year);
            ResultSet rs=ps.executeQuery(); if(rs.next()) return rs.getDouble(1);
        } return 0;
    }

    private Attendance map(ResultSet rs) throws SQLException {
        Attendance a=new Attendance();
        a.setId(rs.getInt("id")); a.setUserId(rs.getInt("user_id")); a.setUsername(rs.getString("username"));
        Date wd=rs.getDate("work_date"); if(wd!=null) a.setWorkDate(wd.toLocalDate());
        Timestamp ci=rs.getTimestamp("check_in"); if(ci!=null) a.setCheckIn(ci.toLocalDateTime());
        Timestamp co=rs.getTimestamp("check_out"); if(co!=null) a.setCheckOut(co.toLocalDateTime());
        a.setTotalHours(rs.getDouble("total_hours"));
        a.setNote(rs.getString("note"));
        return a;
    }
}
