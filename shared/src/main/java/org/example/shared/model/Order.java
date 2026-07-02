package org.example.shared.model;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
public class Order implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id,customerId,createdByUserId;
    private String customerName,status,note;
    private BigDecimal subAmount;    // tổng tiền trước giảm giá
    private BigDecimal discountAmount; // số tiền giảm từ voucher
    private BigDecimal totalAmount;  // sau giảm giá
    private String voucherCode;
    private int pointsEarned;        // điểm tích được từ đơn này
    private LocalDateTime createdAt;
    private List<OrderItem> items = new ArrayList<>();

    public int getId(){return id;} public void setId(int i){id=i;}
    public int getCustomerId(){return customerId;} public void setCustomerId(int c){customerId=c;}
    public String getCustomerName(){return customerName;} public void setCustomerName(String c){customerName=c;}
    public int getCreatedByUserId(){return createdByUserId;} public void setCreatedByUserId(int c){createdByUserId=c;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime d){createdAt=d;}
    public String getStatus(){return status;} public void setStatus(String s){status=s;}
    public BigDecimal getSubAmount(){return subAmount;} public void setSubAmount(BigDecimal s){subAmount=s;}
    public BigDecimal getDiscountAmount(){return discountAmount;} public void setDiscountAmount(BigDecimal d){discountAmount=d;}
    public BigDecimal getTotalAmount(){return totalAmount;} public void setTotalAmount(BigDecimal t){totalAmount=t;}
    public String getVoucherCode(){return voucherCode;} public void setVoucherCode(String v){voucherCode=v;}
    public int getPointsEarned(){return pointsEarned;} public void setPointsEarned(int p){pointsEarned=p;}
    public String getNote(){return note;} public void setNote(String n){note=n;}
    public List<OrderItem> getItems(){return items;} public void setItems(List<OrderItem> i){items=i;}
}
