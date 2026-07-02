package org.example.server.service;
import org.example.shared.dto.Response;
import org.example.shared.model.User;
import org.example.server.config.AppLogger;
import org.example.server.dao.UserDAO;
import org.example.server.security.*;
import java.util.Map;
public class AuthService {
    private static final int MAX_FAIL=5;
    private final UserDAO dao=new UserDAO();
    public Response login(Map<String,String> creds){
        String u=creds.get("username"),p=creds.get("password");
        try{
            User user=dao.findByUsername(u);
            if(user==null) return Response.error("Ten dang nhap hoac mat khau khong dung.");
            if(!user.isActive()) return Response.error("Tai khoan da bi khoa.");
            if(!PasswordUtil.verify(p,user.getPasswordHash())){
                dao.incrementFailed(u);
                int att=user.getFailedLoginAttempts()+1;
                if(att>=MAX_FAIL){dao.lockAccount(u);return Response.error("Dang nhap sai "+MAX_FAIL+" lan. Tai khoan bi khoa.");}
                return Response.error("Mat khau sai. Con "+(MAX_FAIL-att)+" lan.");
            }
            dao.resetFailed(u);
            String token=SessionManager.createSession(user);
            AppLogger.info("Login: "+u+" ["+user.getRole()+"]");
            user.setPasswordHash(null);
            return Response.ok(Map.of("token",token,"user",user));
        }catch(Exception e){return Response.error("Loi server: "+e.getMessage());}
    }
    public Response logout(String token){SessionManager.invalidate(token);return Response.ok("Dang xuat thanh cong.",null);}
}
