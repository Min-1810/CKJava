package org.example.server.service;
import org.example.shared.dto.*;
import org.example.shared.model.Customer;
import org.example.server.dao.CustomerDAO;
import org.example.server.util.XmlUtil;
import java.util.List;
public class CustomerService {
    private final CustomerDAO dao=new CustomerDAO();
    public Response getAll(SearchFilter f){try{return Response.ok(dao.search(f));}catch(Exception e){return Response.error(e.getMessage());}}
    public Response getAll(){try{return Response.ok(dao.findAll());}catch(Exception e){return Response.error(e.getMessage());}}
    public Response add(Customer c){
        try{if(c.getName()==null||c.getName().isBlank())return Response.error("Ten khong duoc de trong.");
            dao.insert(c);return Response.ok("Them thanh cong.",c);}catch(Exception e){return Response.error(e.getMessage());}
    }
    public Response update(Customer c){try{dao.update(c);return Response.ok("Cap nhat thanh cong.",c);}catch(Exception e){return Response.error(e.getMessage());}}
    public Response delete(int id){try{dao.delete(id);return Response.ok("Xoa thanh cong.",null);}catch(Exception e){return Response.error(e.getMessage());}}
    public Response exportXml(){try{return Response.ok(XmlUtil.customersToXml(dao.findAll()));}catch(Exception e){return Response.error(e.getMessage());}}
    public Response importXml(String xml){try{List<Customer> list=XmlUtil.xmlToCustomers(xml);int cnt=0;for(Customer c:list){if(c.getName()!=null&&!c.getName().isBlank()){dao.insert(c);cnt++;}}return Response.ok("Nhap "+cnt+" khach hang.",null);}catch(Exception e){return Response.error(e.getMessage());}}
}
