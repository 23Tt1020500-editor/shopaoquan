package model;

public class CartItem {
  private int productId;
  private String name;
  private int price;
  private String image;
  private String size;
  private int qty;

  public CartItem(){}
  public CartItem(int productId, String name, int price, String image, String size, int qty){
    this.productId=productId; this.name=name; this.price=price;
    this.image=image; this.size=size; this.qty=qty;
  }
  public int getProductId(){return productId;} public void setProductId(int id){this.productId=id;}
  public String getName(){return name;} public void setName(String n){this.name=n;}
  public int getPrice(){return price;} public void setPrice(int p){this.price=p;}
  public String getImage(){return image;} public void setImage(String i){this.image=i;}
  public String getSize(){return size;} public void setSize(String s){this.size=s;}
  public int getQty(){return qty;} public void setQty(int q){this.qty=q;}
  public int getTotal(){return price * qty;}
}