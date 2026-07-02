package org.example.server.service;
import org.example.shared.dto.*;
import org.example.shared.model.Product;
import org.example.server.config.AppLogger;
import org.example.server.dao.ProductDAO;
import org.example.server.util.XmlUtil;
import java.util.List;
import java.util.Map;
public class ProductService {
    private final ProductDAO dao=new ProductDAO();
    public Response getAll(SearchFilter f){try{return Response.ok(Map.of("items",dao.search(f),"total",dao.countAll()));}catch(Exception e){return Response.error(e.getMessage());}}
    public Response getById(int id){try{Product p=dao.findById(id);return p==null?Response.error("Khong tim thay"):Response.ok(p);}catch(Exception e){return Response.error(e.getMessage());}}
    public Response add(Product p){
        try{if(p.getName()==null||p.getName().isBlank())return Response.error("Ten san pham khong duoc de trong.");
            if(p.getPrice()==null||p.getPrice().signum()<0)return Response.error("Gia khong hop le.");
            dao.insert(p);AppLogger.info("Product added: "+p.getName());return Response.ok("Them thanh cong.",p);}catch(Exception e){return Response.error(e.getMessage());}
    }
    public Response update(Product p){
        try{if(p.getName()==null||p.getName().isBlank())return Response.error("Ten khong duoc de trong.");
            dao.update(p);return Response.ok("Cap nhat thanh cong.",p);}catch(Exception e){return Response.error(e.getMessage());}
    }
    public Response delete(int id){try{dao.delete(id);return Response.ok("Xoa thanh cong.",null);}catch(Exception e){return Response.error(e.getMessage());}}
    public Response exportXml(){try{return Response.ok(XmlUtil.productsToXml(dao.findAll()));}catch(Exception e){return Response.error(e.getMessage());}}
    public Response importXml(String xml){try{List<Product> list=XmlUtil.xmlToProducts(xml);int cnt=0;for(Product p:list){if(p.getName()!=null&&!p.getName().isBlank()){dao.insert(p);cnt++;}}return Response.ok("Nhap "+cnt+" san pham.",null);}catch(Exception e){return Response.error(e.getMessage());}}
}
