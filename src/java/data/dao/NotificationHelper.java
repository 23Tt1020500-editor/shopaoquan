package data.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class NotificationHelper {
  public static void create(Connection con, int userId, String title, String message, String link) {
    try (PreparedStatement ps = con.prepareStatement(
        "INSERT INTO notifications (user_id, title, message, link) VALUES (?,?,?,?)")) {
      ps.setInt(1, userId);
      ps.setString(2, title);
      ps.setString(3, message);
      ps.setString(4, link);
      ps.executeUpdate();
    } catch (Exception e) {
    }
  }
}