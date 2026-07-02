package org.example.shared.model;
import java.io.Serializable;
import java.math.BigDecimal;
public class Product implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id; private String name,category,description; private BigDecimal price; private int quantity; private boolean active=true;
    private int lowStockThreshold=5; // ngưỡng cảnh báo tồn kho thấp
    public Product(){}
    public int getId(){return id;} public void setId(int i){id=i;}
    public String getName(){return name;} public void setName(String n){name=n;}
    public String getCategory(){return category;} public void setCategory(String c){category=c;}
    public BigDecimal getPrice(){return price;} public void setPrice(BigDecimal p){price=p;}
    public int getQuantity(){return quantity;} public void setQuantity(int q){quantity=q;}
    public String getDescription(){return description;} public void setDescription(String d){description=d;}
    public boolean isActive(){return active;} public void setActive(boolean a){active=a;}
    public int getLowStockThreshold(){return lowStockThreshold;} public void setLowStockThreshold(int t){lowStockThreshold=t;}
}
