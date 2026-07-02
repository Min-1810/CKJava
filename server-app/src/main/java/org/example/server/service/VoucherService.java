package org.example.server.service;
import org.example.shared.dto.Response;
import org.example.shared.model.Voucher;
import org.example.server.config.AppLogger;
import org.example.server.dao.*;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Map;
public class VoucherService {
    private final VoucherDAO voucherDao = new VoucherDAO();
    private final CustomerDAO customerDao = new CustomerDAO();

    public Response getAll(){
        try{ return Response.ok(voucherDao.findAll()); } catch(Exception e){ return Response.error(e.getMessage()); }
    }
    public Response getRedeemable(){
        try{ return Response.ok(voucherDao.findActiveRedeemable()); } catch(Exception e){ return Response.error(e.getMessage()); }
    }
    public Response add(Voucher v){
        try{
            if(v.getCode()==null||v.getCode().isBlank()) return Response.error("Ma voucher khong duoc trong.");
            if(voucherDao.findByCode(v.getCode())!=null) return Response.error("Ma voucher da ton tai.");
            if(v.getValue()==null||v.getValue().signum()<0) return Response.error("Gia tri giam gia khong hop le.");
            v.setActive(true);
            voucherDao.insert(v);
            AppLogger.info("Voucher created: "+v.getCode());
            return Response.ok("Tao voucher thanh cong.",v);
        }catch(Exception e){ return Response.error(e.getMessage()); }
    }
    public Response update(Voucher v){
        try{ voucherDao.update(v); return Response.ok("Cap nhat voucher thanh cong.",v); } catch(Exception e){ return Response.error(e.getMessage()); }
    }
    public Response delete(int id){
        try{ voucherDao.delete(id); return Response.ok("Xoa voucher thanh cong.",null); } catch(Exception e){ return Response.error(e.getMessage()); }
    }

    // Kiem tra voucher hop le cho 1 don hang co tong tien orderAmount, tra ve so tien duoc giam
    public Response validateVoucher(String code, BigDecimal orderAmount){
        try{
            Voucher v = voucherDao.findByCode(code);
            if(v==null) return Response.error("Ma voucher khong ton tai.");
            if(!v.isActive()) return Response.error("Voucher da bi vo hieu hoa.");
            if(v.getExpiryDate()!=null && v.getExpiryDate().isBefore(LocalDate.now())) return Response.error("Voucher da het han.");
            if(v.getUsageLimit()>0 && v.getUsedCount()>=v.getUsageLimit()) return Response.error("Voucher da het luot su dung.");
            if(v.getMinOrderAmount()!=null && orderAmount.compareTo(v.getMinOrderAmount())<0)
                return Response.error("Don hang toi thieu "+v.getMinOrderAmount()+"d de dung voucher nay.");

            BigDecimal discount = "PERCENT".equals(v.getType())
                ? orderAmount.multiply(v.getValue()).divide(BigDecimal.valueOf(100))
                : v.getValue();
            if(discount.compareTo(orderAmount)>0) discount = orderAmount; // khong giam qua tong tien

            return Response.ok(Map.of("voucher", v, "discountAmount", discount));
        }catch(Exception e){ return Response.error(e.getMessage()); }
    }

    // Doi diem tich luy lay voucher
    public Response redeemPoints(int customerId, int voucherId){
        try{
            Voucher v = findVoucherById(voucherId);
            if(v==null) return Response.error("Khong tim thay voucher.");
            if(v.getPointsCost()<=0) return Response.error("Voucher nay khong the doi bang diem.");

            boolean ok = customerDao.deductPoints(customerId, v.getPointsCost());
            if(!ok) return Response.error("Khong du diem tich luy de doi voucher nay.");

            AppLogger.info("Customer "+customerId+" redeemed voucher "+v.getCode()+" for "+v.getPointsCost()+" points");
            return Response.ok("Doi voucher thanh cong! Ma: "+v.getCode(), v);
        }catch(Exception e){ return Response.error(e.getMessage()); }
    }

    private Voucher findVoucherById(int id) throws SQLException {
        for(Voucher v: voucherDao.findAll()) if(v.getId()==id) return v;
        return null;
    }
}
