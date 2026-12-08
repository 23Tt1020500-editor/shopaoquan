package data.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class OrderHistory {
  public static void log(Connection con, int orderId, String oldStatus, String newStatus, String changedBy, String reason) {
    try (PreparedStatement ps = con.prepareStatement(
        "INSERT INTO order_status_history (order_id, old_status, new_status, changed_by, reason) VALUES (?,?,?,?,?)")) {
      ps.setInt(1, orderId);
      ps.setString(2, oldStatus);
      ps.setString(3, newStatus);
      ps.setString(4, changedBy);
      ps.setString(5, reason);
      ps.executeUpdate();
    } catch (Exception e) {
    }
  }
}