package org.example.shared.model;
import java.io.Serializable;
import java.math.BigDecimal;
public class StockTransactionItem implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id, transactionId, productId, quantity;
    private String productName;
    private BigDecimal unitPrice, subtotal;

    public StockTransactionItem(){}
    public StockTransactionItem(int productId,String productName,int quantity,BigDecimal unitPrice){
        this.productId=productId; this.productName=productName; this.quantity=quantity; this.unitPrice=unitPrice;
        this.subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
    public int getId(){return id;} public void setId(int i){id=i;}
    public int getTransactionId(){return transactionId;} public void setTransactionId(int t){transactionId=t;}
    public int getProductId(){return productId;} public void setProductId(int p){productId=p;}
    public String getProductName(){return productName;} public void setProductName(String p){productName=p;}
    public int getQuantity(){return quantity;} public void setQuantity(int q){quantity=q;}
    public BigDecimal getUnitPrice(){return unitPrice;} public void setUnitPrice(BigDecimal u){unitPrice=u;}
    public BigDecimal getSubtotal(){return subtotal;} public void setSubtotal(BigDecimal s){subtotal=s;}
}
