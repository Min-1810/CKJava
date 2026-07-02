package org.example.server.service;
import org.example.shared.dto.Response;
import org.example.shared.model.User;
import org.example.server.dao.UserDAO;
import org.example.server.security.PasswordUtil;
import java.util.*;
public class UserService {
    private final UserDAO dao=new UserDAO();
    public Response getAll(){try{var list=dao.findAll();list.forEach(u->u.setPasswordHash(null));return Response.ok(list);}catch(Exception e){return Response.error(e.getMessage());}}
    public Response getAllStaff(){try{var list=dao.findAllStaff();list.forEach(u->u.setPasswordHash(null));return Response.ok(list);}catch(Exception e){return Response.error(e.getMessage());}}

    // Admin tao tai khoan nhan vien moi
    public Response add(Map<String,Object> d){
        try{
            String u=(String)d.get("username"), p=(String)d.get("password"), r=(String)d.get("role");
            if(u==null||u.isBlank())return Response.error("Username khong duoc trong.");
            if(p==null||p.length()<6)return Response.error("Mat khau toi thieu 6 ky tu.");
            if(dao.findByUsername(u)!=null)return Response.error("Username da ton tai.");
            User usr=new User();
            usr.setUsername(u);usr.setPasswordHash(PasswordUtil.hash(p));usr.setRole("ADMIN".equals(r)?"ADMIN":"USER");usr.setActive(true);
            usr.setFullName((String)d.get("fullName"));usr.setPhone((String)d.get("phone"));usr.setEmail((String)d.get("email"));usr.setAddress((String)d.get("address"));
            Object rate=d.get("hourlyRate");
            usr.setHourlyRate(rate!=null?new java.math.BigDecimal(rate.toString()):java.math.BigDecimal.ZERO);
            dao.insert(usr);usr.setPasswordHash(null);
            return Response.ok("Tao tai khoan thanh cong.",usr);
        }catch(Exception e){return Response.error(e.getMessage());}
    }
    // Admin sua thong tin + quyen + luong cua nhan vien
    public Response update(User u){try{dao.update(u);return Response.ok("Cap nhat thanh cong.",null);}catch(Exception e){return Response.error(e.getMessage());}}

    // Nhan vien tu sua thong tin ca nhan cua minh (khong duoc doi role/active)
    public Response updateOwnProfile(User u){
        try{
            if(u.getFullName()==null||u.getFullName().isBlank()) return Response.error("Ho ten khong duoc trong.");
            dao.updateOwnProfile(u);
            return Response.ok("Cap nhat thong tin ca nhan thanh cong.",null);
        }catch(Exception e){return Response.error(e.getMessage());}
    }

    public Response delete(int id){try{dao.delete(id);return Response.ok("Vo hieu hoa thanh cong.",null);}catch(Exception e){return Response.error(e.getMessage());}}
    public Response changePassword(Map<String,Object> d){
        try{int id=(int)d.get("userId");String np=(String)d.get("newPassword");
            if(np==null||np.length()<6)return Response.error("Mat khau toi thieu 6 ky tu.");
            dao.updatePassword(id,PasswordUtil.hash(np));return Response.ok("Doi mat khau thanh cong.",null);}catch(Exception e){return Response.error(e.getMessage());}
    }
}
