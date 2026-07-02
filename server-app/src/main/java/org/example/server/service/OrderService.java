package org.example.server.service;
import org.example.shared.dto.*;
import org.example.shared.model.Order;
import org.example.server.config.AppLogger;
import org.example.server.dao.OrderDAO;
public class OrderService {
    private final OrderDAO dao = new OrderDAO();
    public Response getAll(SearchFilter f){try{return Response.ok(dao.search(f));}catch(Exception e){return Response.error(e.getMessage());}}
    public Response getById(int id){try{Order o=dao.findById(id);return o==null?Response.error("Khong tim thay"):Response.ok(o);}catch(Exception e){return Response.error(e.getMessage());}}
    public Response create(Order o){
        try{
            if(o.getItems()==null||o.getItems().isEmpty())return Response.error("Don hang phai co san pham.");
            // Dam bao sub/discount/total nhat quan - neu client khong gui discount thi mac dinh 0
            if(o.getDiscountAmount()==null) o.setDiscountAmount(java.math.BigDecimal.ZERO);
            if(o.getSubAmount()==null) o.setSubAmount(o.getTotalAmount());
            dao.insertWithTransaction(o);
            AppLogger.info("Order created: #"+o.getId()+" voucher="+o.getVoucherCode()+" points="+o.getPointsEarned());
            return Response.ok("Tao don hang thanh cong.",o);
        }catch(Exception e){AppLogger.error(e.getMessage());return Response.error(e.getMessage());}
    }
    public Response updateStatus(int id,String status){try{dao.updateStatus(id,status);return Response.ok("Cap nhat trang thai thanh cong.",null);}catch(Exception e){return Response.error(e.getMessage());}}
    public Response getDashboard(){try{return Response.ok(dao.getDashboardStats());}catch(Exception e){return Response.error(e.getMessage());}}
}
