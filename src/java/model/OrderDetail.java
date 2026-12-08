package model;

public class OrderDetail {
  private int productId;
  private String productName;
  private String size;
  private int price;
  private int qty;

  public int getProductId(){return productId;} public void setProductId(int id){this.productId=id;}
  public String getProductName(){return productName;} public void setProductName(String n){this.productName=n;}
  public String getSize(){return size;} public void setSize(String s){this.size=s;}
  public int getPrice(){return price;} public void setPrice(int p){this.price=p;}
  public int getQty(){return qty;} public void setQty(int q){this.qty=q;}
}