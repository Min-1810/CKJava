package org.example.shared.model;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
public class Voucher implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private String code, type; // type: PERCENT, AMOUNT
    private BigDecimal value;  // % hoặc số tiền tùy type
    private BigDecimal minOrderAmount;
    private int pointsCost;    // số điểm cần đổi (0 = voucher admin tạo tự do, không cần đổi điểm)
    private LocalDate expiryDate;
    private int usageLimit, usedCount;
    private boolean active;

    public int getId(){return id;} public void setId(int i){id=i;}
    public String getCode(){return code;} public void setCode(String c){code=c;}
    public String getType(){return type;} public void setType(String t){type=t;}
    public BigDecimal getValue(){return value;} public void setValue(BigDecimal v){value=v;}
    public BigDecimal getMinOrderAmount(){return minOrderAmount;} public void setMinOrderAmount(BigDecimal m){minOrderAmount=m;}
    public int getPointsCost(){return pointsCost;} public void setPointsCost(int p){pointsCost=p;}
    public LocalDate getExpiryDate(){return expiryDate;} public void setExpiryDate(LocalDate e){expiryDate=e;}
    public int getUsageLimit(){return usageLimit;} public void setUsageLimit(int u){usageLimit=u;}
    public int getUsedCount(){return usedCount;} public void setUsedCount(int u){usedCount=u;}
    public boolean isActive(){return active;} public void setActive(boolean a){active=a;}
}
