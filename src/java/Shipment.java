package model;

import java.sql.Timestamp;

public class Shipment {
  private int id;
  private int orderId;
  private String customerName;
  private String phone;
  private String address;
  private String orderStatus;
  private int total;
  private String carrier;
  private String trackingCode;
  private String status;
  private String failReason;
  private String proofImage;
  private Timestamp updatedAt;

  public int getId() { return id; }
  public void setId(int id) { this.id = id; }
  public int getOrderId() { return orderId; }
  public void setOrderId(int orderId) { this.orderId = orderId; }
  public String getCustomerName() { return customerName; }
  public void setCustomerName(String customerName) { this.customerName = customerName; }
  public String getPhone() { return phone; }
  public void setPhone(String phone) { this.phone = phone; }
  public String getAddress() { return address; }
  public void setAddress(String address) { this.address = address; }
  public String getOrderStatus() { return orderStatus; }
  public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }
  public int getTotal() { return total; }
  public void setTotal(int total) { this.total = total; }
  public String getCarrier() { return carrier; }
  public void setCarrier(String carrier) { this.carrier = carrier; }
  public String getTrackingCode() { return trackingCode; }
  public void setTrackingCode(String trackingCode) { this.trackingCode = trackingCode; }
  public String getStatus() { return status; }
  public void setStatus(String status) { this.status = status; }
  public String getFailReason() { return failReason; }
  public void setFailReason(String failReason) { this.failReason = failReason; }
  public String getProofImage() { return proofImage; }
  public void setProofImage(String proofImage) { this.proofImage = proofImage; }
  public Timestamp getUpdatedAt() { return updatedAt; }
  public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
}