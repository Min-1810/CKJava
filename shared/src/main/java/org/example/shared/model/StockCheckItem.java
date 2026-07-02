package org.example.shared.model;
import java.io.Serializable;
public class StockCheckItem implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id, checkId, productId;
    private String productName;
    private int systemQuantity; // tồn kho trong hệ thống
    private int actualQuantity; // tồn kho thực tế đếm được
    private int difference;     // actual - system

    public int getId(){return id;} public void setId(int i){id=i;}
    public int getCheckId(){return checkId;} public void setCheckId(int c){checkId=c;}
    public int getProductId(){return productId;} public void setProductId(int p){productId=p;}
    public String getProductName(){return productName;} public void setProductName(String p){productName=p;}
    public int getSystemQuantity(){return systemQuantity;} public void setSystemQuantity(int s){systemQuantity=s;}
    public int getActualQuantity(){return actualQuantity;} public void setActualQuantity(int a){actualQuantity=a; recalc();}
    public int getDifference(){return difference;}
    private void recalc(){ difference = actualQuantity - systemQuantity; }
}
