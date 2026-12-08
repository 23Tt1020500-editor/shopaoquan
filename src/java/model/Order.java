package model;

import java.sql.Timestamp;

public class Order {
  private int id;
  private String name;
  private String phone;
  private String address;
  private String paymentMethod;
  private String status;
  private int total;
  private Timestamp createdAt;
  private String returnReason;
  private String returnBank;
  private String returnAccount;
  private String returnImage;
  private String returnVideo;
  private int refundAmount;
  private String returnAdminNote;

  public int getId() { return id; }
  public void setId(int id) { this.id = id; }
  public String getName() { return name; }
  public void setName(String name) { this.name = name; }
  public String getPhone() { return phone; }
  public void setPhone(String phone) { this.phone = phone; }
  public String getAddress() { return address; }
  public void setAddress(String address) { this.address = address; }
  public String getPaymentMethod() { return paymentMethod; }
  public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
  public String getStatus() { return status; }
  public void setStatus(String status) { this.status = status; }
  public int getTotal() { return total; }
  public void setTotal(int total) { this.total = total; }
  public Timestamp getCreatedAt() { return createdAt; }
  public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
  public String getReturnReason() { return returnReason; }
  public void setReturnReason(String returnReason) { this.returnReason = returnReason; }
  public String getReturnBank() { return returnBank; }
  public void setReturnBank(String returnBank) { this.returnBank = returnBank; }
  public String getReturnAccount() { return returnAccount; }
  public void setReturnAccount(String returnAccount) { this.returnAccount = returnAccount; }
  public String getReturnImage() { return returnImage; }
  public void setReturnImage(String returnImage) { this.returnImage = returnImage; }
  public String getReturnVideo() { return returnVideo; }
  public void setReturnVideo(String returnVideo) { this.returnVideo = returnVideo; }
  public int getRefundAmount() { return refundAmount; }
  public void setRefundAmount(int refundAmount) { this.refundAmount = refundAmount; }
  public String getReturnAdminNote() { return returnAdminNote; }
  public void setReturnAdminNote(String returnAdminNote) { this.returnAdminNote = returnAdminNote; }
}