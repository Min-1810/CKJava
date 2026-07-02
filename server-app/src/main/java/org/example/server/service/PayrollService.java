package org.example.server.service;
import org.example.shared.dto.Response;
import org.example.shared.model.*;
import org.example.server.config.AppLogger;
import org.example.server.dao.*;
import java.util.*;
public class PayrollService {
    private final PayrollDAO payrollDao = new PayrollDAO();
    private final AttendanceDAO attDao = new AttendanceDAO();
    private final UserDAO userDao = new UserDAO();

    // Tinh luong cho 1 nhan vien dua tren tong gio cong trong thang
    public Response calculate(int userId,int month,int year){
        try{
            User user = userDao.findById(userId);
            if(user==null) return Response.error("Khong tim thay nhan vien.");
            double hours = attDao.sumHoursByUserMonth(userId,month,year);
            var hourlyRate = user.getHourlyRate()!=null?user.getHourlyRate():java.math.BigDecimal.ZERO;
            Payroll p = payrollDao.calculate(userId,month,year,hours,hourlyRate);
            AppLogger.info("Payroll calculated: user="+userId+" "+month+"/"+year);
            return Response.ok("Tinh luong thanh cong.",p);
        }catch(Exception e){ return Response.error(e.getMessage()); }
    }

    // Tinh luong cho TAT CA nhan vien trong thang (Admin dung 1 lan cuoi thang)
    public Response calculateAll(int month,int year){
        try{
            List<User> staff = userDao.findAllStaff();
            List<Payroll> results = new ArrayList<>();
            for(User u: staff){
                double hours = attDao.sumHoursByUserMonth(u.getId(),month,year);
                var rate = u.getHourlyRate()!=null?u.getHourlyRate():java.math.BigDecimal.ZERO;
                results.add(payrollDao.calculate(u.getId(),month,year,hours,rate));
            }
            AppLogger.info("Payroll calculated for ALL staff: "+month+"/"+year);
            return Response.ok("Da tinh luong cho "+results.size()+" nhan vien.",results);
        }catch(Exception e){ return Response.error(e.getMessage()); }
    }

    public Response getByMonth(int month,int year){
        try{ return Response.ok(payrollDao.findByMonth(month,year)); } catch(Exception e){ return Response.error(e.getMessage()); }
    }
    public Response getByUser(int userId){
        try{ return Response.ok(payrollDao.findByUser(userId)); } catch(Exception e){ return Response.error(e.getMessage()); }
    }
    public Response markPaid(int payrollId){
        try{ payrollDao.markPaid(payrollId); AppLogger.info("Payroll marked PAID: id="+payrollId); return Response.ok("Da danh dau thanh toan.",null); }
        catch(Exception e){ return Response.error(e.getMessage()); }
    }
}
