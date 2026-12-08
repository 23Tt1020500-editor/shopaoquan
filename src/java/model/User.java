package model;

public class User {
  private int id;
  private String name;
  private String email;
  private String phone;
  private String password;
  private String role = "Khach";
  private String status = "Hoat dong";

  public User(){}
  public User(int id, String name, String email, String phone, String password, String role, String status){
    this.id=id; this.name=name; this.email=email; this.phone=phone;
    this.password=password; this.role=role; this.status=status;
  }
  public int getId(){return id;} public void setId(int id){this.id=id;}
  public String getName(){return name;} public void setName(String n){this.name=n;}
  public String getEmail(){return email;} public void setEmail(String e){this.email=e;}
  public String getPhone(){return phone;} public void setPhone(String p){this.phone=p;}
  public String getPassword(){return password;} public void setPassword(String p){this.password=p;}
  public String getRole(){return role;} public void setRole(String r){this.role=r;}
  public String getStatus(){return status;} public void setStatus(String s){this.status=s;}
}