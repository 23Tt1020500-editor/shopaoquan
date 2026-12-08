package model;

import java.sql.Timestamp;

public class ChatMessage {
  private int id;
  private int userId;
  private String sender;
  private String message;
  private String productName;
  private String attachment;
  private String attachmentType;
  private Timestamp createdAt;
  private boolean read;

  public int getId() { return id; }
  public void setId(int id) { this.id = id; }
  public int getUserId() { return userId; }
  public void setUserId(int userId) { this.userId = userId; }
  public String getSender() { return sender; }
  public void setSender(String sender) { this.sender = sender; }
  public String getMessage() { return message; }
  public void setMessage(String message) { this.message = message; }
  public String getProductName() { return productName; }
  public void setProductName(String productName) { this.productName = productName; }
  public String getAttachment() { return attachment; }
  public void setAttachment(String attachment) { this.attachment = attachment; }
  public String getAttachmentType() { return attachmentType; }
  public void setAttachmentType(String attachmentType) { this.attachmentType = attachmentType; }
  public Timestamp getCreatedAt() { return createdAt; }
  public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
  public boolean isRead() { return read; }
  public void setRead(boolean read) { this.read = read; }
}