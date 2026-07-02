package org.example.shared.model;
import java.io.Serializable;
import java.math.BigDecimal;
public class Payroll implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id, userId, month, year;
    private String username;
    private double totalHours;
    private BigDecimal hourlyRate, totalSalary;
    private String status; // DRAFT, PAID
    private java.time.LocalDateTime calculatedAt;

    public int getId(){return id;} public void setId(int i){id=i;}
    public int getUserId(){return userId;} public void setUserId(int u){userId=u;}
    public String getUsername(){return username;} public void setUsername(String u){username=u;}
    public int getMonth(){return month;} public void setMonth(int m){month=m;}
    public int getYear(){return year;} public void setYear(int y){year=y;}
    public double getTotalHours(){return totalHours;} public void setTotalHours(double h){totalHours=h;}
    public BigDecimal getHourlyRate(){return hourlyRate;} public void setHourlyRate(BigDecimal h){hourlyRate=h;}
    public BigDecimal getTotalSalary(){return totalSalary;} public void setTotalSalary(BigDecimal t){totalSalary=t;}
    public String getStatus(){return status;} public void setStatus(String s){status=s;}
    public java.time.LocalDateTime getCalculatedAt(){return calculatedAt;} public void setCalculatedAt(java.time.LocalDateTime c){calculatedAt=c;}
}
