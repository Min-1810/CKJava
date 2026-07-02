package org.example.shared.model;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.*;
public class StockCheck implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id, createdByUserId;
    private LocalDateTime checkedAt;
    private String status; // DRAFT, COMPLETED
    private String note;
    private List<StockCheckItem> items = new ArrayList<>();

    public int getId(){return id;} public void setId(int i){id=i;}
    public int getCreatedByUserId(){return createdByUserId;} public void setCreatedByUserId(int u){createdByUserId=u;}
    public LocalDateTime getCheckedAt(){return checkedAt;} public void setCheckedAt(LocalDateTime c){checkedAt=c;}
    public String getStatus(){return status;} public void setStatus(String s){status=s;}
    public String getNote(){return note;} public void setNote(String n){note=n;}
    public List<StockCheckItem> getItems(){return items;} public void setItems(List<StockCheckItem> i){items=i;}
}
