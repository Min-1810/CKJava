package org.example.server.service;
import org.example.shared.dto.Response;
import org.example.shared.model.*;
import org.example.server.config.AppLogger;
import org.example.server.dao.*;
import java.util.List;
public class StockService {
    private final StockTransactionDAO txnDao = new StockTransactionDAO();
    private final StockCheckDAO checkDao = new StockCheckDAO();
    private final ProductDAO productDao = new ProductDAO();

    // ---- Phieu nhap/xuat kho ----
    public Response createTransaction(StockTransaction txn){
        try{
            if(txn.getItems()==null || txn.getItems().isEmpty()) return Response.error("Phieu phai co it nhat 1 san pham.");
            if(!"IMPORT".equals(txn.getType()) && !"EXPORT".equals(txn.getType())) return Response.error("Loai phieu khong hop le.");
            txnDao.insertWithTransaction(txn);
            AppLogger.info("Stock "+txn.getType()+" created: #"+txn.getId());
            return Response.ok("Tao phieu "+("IMPORT".equals(txn.getType())?"nhap":"xuat")+" kho thanh cong.",txn);
        }catch(Exception e){ AppLogger.error(e.getMessage()); return Response.error(e.getMessage()); }
    }
    public Response getTransactions(String type,int page,int pageSize){
        try{ return Response.ok(txnDao.search(type,page,pageSize)); } catch(Exception e){ return Response.error(e.getMessage()); }
    }
    public Response getTransactionById(int id){
        try{ var t=txnDao.findById(id); return t==null?Response.error("Khong tim thay"):Response.ok(t); } catch(Exception e){ return Response.error(e.getMessage()); }
    }

    // ---- Canh bao ton kho thap ----
    public Response getLowStockProducts(){
        try{ return Response.ok(productDao.findLowStock()); } catch(Exception e){ return Response.error(e.getMessage()); }
    }
    public Response updateLowStockThreshold(int productId,int threshold){
        try{ productDao.updateLowStockThreshold(productId,threshold); return Response.ok("Cap nhat nguong canh bao thanh cong.",null); }
        catch(Exception e){ return Response.error(e.getMessage()); }
    }

    // ---- Kiem ke dinh ky ----
    public Response createStockCheck(int userId){
        try{
            StockCheck check = checkDao.createDraft(userId);
            AppLogger.info("Stock check created: #"+check.getId());
            return Response.ok("Tao phieu kiem ke thanh cong.",check);
        }catch(Exception e){ return Response.error(e.getMessage()); }
    }
    public Response updateCheckItem(int itemId,int actualQuantity){
        try{ checkDao.updateActualQuantity(itemId,actualQuantity); return Response.ok("Cap nhat so luong thuc te thanh cong.",null); }
        catch(Exception e){ return Response.error(e.getMessage()); }
    }
    public Response completeStockCheck(int checkId){
        try{
            checkDao.complete(checkId);
            AppLogger.info("Stock check completed: #"+checkId);
            return Response.ok("Hoan tat kiem ke. Ton kho da duoc dong bo.",null);
        }catch(Exception e){ AppLogger.error(e.getMessage()); return Response.error(e.getMessage()); }
    }
    public Response getStockCheckById(int id){
        try{ var c=checkDao.findById(id); return c==null?Response.error("Khong tim thay"):Response.ok(c); } catch(Exception e){ return Response.error(e.getMessage()); }
    }
    public Response getAllStockChecks(){
        try{ return Response.ok(checkDao.findAll()); } catch(Exception e){ return Response.error(e.getMessage()); }
    }
}
