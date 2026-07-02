package org.example.server.service;
import org.example.shared.dto.Response;
import org.example.shared.model.Attendance;
import org.example.server.config.AppLogger;
import org.example.server.dao.AttendanceDAO;
import java.util.List;
public class AttendanceService {
    private final AttendanceDAO dao = new AttendanceDAO();

    public Response checkIn(int userId){
        try{ Attendance a=dao.checkIn(userId); AppLogger.info("Check-in: user="+userId); return Response.ok("Check-in thanh cong.",a); }
        catch(Exception e){ return Response.error(e.getMessage()); }
    }
    public Response checkOut(int userId){
        try{ Attendance a=dao.checkOut(userId); AppLogger.info("Check-out: user="+userId); return Response.ok("Check-out thanh cong.",a); }
        catch(Exception e){ return Response.error(e.getMessage()); }
    }
    public Response getToday(int userId){
        try{ return Response.ok(dao.findTodayByUser(userId)); } catch(Exception e){ return Response.error(e.getMessage()); }
    }
    public Response getByUserMonth(int userId,int month,int year){
        try{ return Response.ok(dao.findByUserAndMonth(userId,month,year)); } catch(Exception e){ return Response.error(e.getMessage()); }
    }
    public Response getAllByMonth(int month,int year){
        try{ return Response.ok(dao.findAllByMonth(month,year)); } catch(Exception e){ return Response.error(e.getMessage()); }
    }
    public Response adminUpdate(Attendance a){
        try{ dao.adminUpdate(a); AppLogger.info("Attendance edited by admin: id="+a.getId()); return Response.ok("Cap nhat cong thanh cong.",null); }
        catch(Exception e){ return Response.error(e.getMessage()); }
    }
}
