package org.example.shared.model;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
public class StockTransaction implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id, createdByUserId;
    private String type; // IMPORT, EXPORT
    private String supplier; // nhà cung cấp (chỉ IMPORT)
    private String reason;   // lý do (chỉ EXPORT — hỏng, mất, trả hàng...)
    private LocalDateTime createdAt;
    private BigDecimal totalValue;
    private String note;
    private List<StockTransactionItem> items = new ArrayList<>();

    public int getId(){return id;} public void setId(int i){id=i;}
    public int getCreatedByUserId(){return createdByUserId;} public void setCreatedByUserId(int u){createdByUserId=u;}
    public String getType(){return type;} public void setType(String t){type=t;}
    public String getSupplier(){return supplier;} public void setSupplier(String s){supplier=s;}
    public String getReason(){return reason;} public void setReason(String r){reason=r;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime c){createdAt=c;}
    public BigDecimal getTotalValue(){return totalValue;} public void setTotalValue(BigDecimal t){totalValue=t;}
    public String getNote(){return note;} public void setNote(String n){note=n;}
    public List<StockTransactionItem> getItems(){return items;} public void setItems(List<StockTransactionItem> i){items=i;}
}
