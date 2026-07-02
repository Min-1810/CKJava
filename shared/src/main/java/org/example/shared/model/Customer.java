package org.example.shared.model;
import java.io.Serializable;
public class Customer implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id; private String name,phone,email,address; private boolean active=true;
    private int loyaltyPoints; // điểm tích lũy

    public Customer(){}
    public int getId(){return id;} public void setId(int i){id=i;}
    public String getName(){return name;} public void setName(String n){name=n;}
    public String getPhone(){return phone;} public void setPhone(String p){phone=p;}
    public String getEmail(){return email;} public void setEmail(String e){email=e;}
    public String getAddress(){return address;} public void setAddress(String a){address=a;}
    public boolean isActive(){return active;} public void setActive(boolean a){active=a;}
    public int getLoyaltyPoints(){return loyaltyPoints;} public void setLoyaltyPoints(int p){loyaltyPoints=p;}
}
