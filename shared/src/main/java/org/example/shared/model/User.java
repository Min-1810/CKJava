package org.example.shared.model;
import java.io.Serializable;
import java.math.BigDecimal;
public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private String username, passwordHash, role; // ADMIN, USER
    private boolean active;
    private int failedLoginAttempts;
    // Thông tin nhân viên
    private String fullName, phone, email, address;
    private BigDecimal hourlyRate;   // đơn giá lương/giờ
    private java.time.LocalDate hireDate;

    public User(){}
    public User(int id,String username,String role,boolean active){this.id=id;this.username=username;this.role=role;this.active=active;}

    public int getId(){return id;} public void setId(int i){id=i;}
    public String getUsername(){return username;} public void setUsername(String u){username=u;}
    public String getPasswordHash(){return passwordHash;} public void setPasswordHash(String p){passwordHash=p;}
    public String getRole(){return role;} public void setRole(String r){role=r;}
    public boolean isActive(){return active;} public void setActive(boolean a){active=a;}
    public int getFailedLoginAttempts(){return failedLoginAttempts;} public void setFailedLoginAttempts(int f){failedLoginAttempts=f;}
    public String getFullName(){return fullName;} public void setFullName(String f){fullName=f;}
    public String getPhone(){return phone;} public void setPhone(String p){phone=p;}
    public String getEmail(){return email;} public void setEmail(String e){email=e;}
    public String getAddress(){return address;} public void setAddress(String a){address=a;}
    public BigDecimal getHourlyRate(){return hourlyRate;} public void setHourlyRate(BigDecimal h){hourlyRate=h;}
    public java.time.LocalDate getHireDate(){return hireDate;} public void setHireDate(java.time.LocalDate d){hireDate=d;}

    public boolean isAdmin(){return "ADMIN".equals(role);}
}
