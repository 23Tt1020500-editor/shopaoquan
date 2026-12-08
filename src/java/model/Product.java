package model;

public class Product {
  private int id;
  private String name;
  private int price;
  private String image;
  private String description;
  private int categoryId;
  private int stock;
  private int stockS;
  private int stockM;
  private int stockL;
  private int stockXl;
  private int stockXxl;

  public int getId(){return id;} public void setId(int id){this.id=id;}
  public String getName(){return name;} public void setName(String n){this.name=n;}
  public int getPrice(){return price;} public void setPrice(int p){this.price=p;}
  public String getImage(){return image;} public void setImage(String i){this.image=i;}
  public String getDescription(){return description;} public void setDescription(String d){this.description=d;}
  public int getCategoryId(){return categoryId;} public void setCategoryId(int c){this.categoryId=c;}
  public int getStock(){return stock;} public void setStock(int s){this.stock=s;}
  public int getStockS(){return stockS;} public void setStockS(int s){this.stockS=s;}
  public int getStockM(){return stockM;} public void setStockM(int s){this.stockM=s;}
  public int getStockL(){return stockL;} public void setStockL(int s){this.stockL=s;}
  public int getStockXl(){return stockXl;} public void setStockXl(int s){this.stockXl=s;}
  public int getStockXxl(){return stockXxl;} public void setStockXxl(int s){this.stockXxl=s;}
}