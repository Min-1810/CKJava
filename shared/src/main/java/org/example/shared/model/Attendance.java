package org.example.shared.model;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
public class Attendance implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id, userId;
    private String username; // denormalized để hiển thị
    private LocalDate workDate;
    private LocalDateTime checkIn, checkOut;
    private double totalHours; // tính sẵn khi checkout
    private String note;

    public int getId(){return id;} public void setId(int i){id=i;}
    public int getUserId(){return userId;} public void setUserId(int u){userId=u;}
    public String getUsername(){return username;} public void setUsername(String u){username=u;}
    public LocalDate getWorkDate(){return workDate;} public void setWorkDate(LocalDate d){workDate=d;}
    public LocalDateTime getCheckIn(){return checkIn;} public void setCheckIn(LocalDateTime c){checkIn=c;}
    public LocalDateTime getCheckOut(){return checkOut;} public void setCheckOut(LocalDateTime c){checkOut=c;}
    public double getTotalHours(){return totalHours;} public void setTotalHours(double h){totalHours=h;}
    public String getNote(){return note;} public void setNote(String n){note=n;}
}
