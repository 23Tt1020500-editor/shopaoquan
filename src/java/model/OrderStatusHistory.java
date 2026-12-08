package model;

import java.sql.Timestamp;

public class OrderStatusHistory {
  private int id;
  private int orderId;
  private String oldStatus;
  private String newStatus;
  private String changedBy;
  private String reason;
  private Timestamp createdAt;

  public int getId() { return id; }
  public void setId(int id) { this.id = id; }
  public int getOrderId() { return orderId; }
  public void setOrderId(int orderId) { this.orderId = orderId; }
  public String getOldStatus() { return oldStatus; }
  public void setOldStatus(String oldStatus) { this.oldStatus = oldStatus; }
  public String getNewStatus() { return newStatus; }
  public void setNewStatus(String newStatus) { this.newStatus = newStatus; }
  public String getChangedBy() { return changedBy; }
  public void setChangedBy(String changedBy) { this.changedBy = changedBy; }
  public String getReason() { return reason; }
  public void setReason(String reason) { this.reason = reason; }
  public Timestamp getCreatedAt() { return createdAt; }
  public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}