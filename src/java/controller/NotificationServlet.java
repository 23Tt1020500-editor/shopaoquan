package controller;

import data.dao.Database;
import java.io.IOException;
import java.sql.*;
import java.util.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.Notification;

@WebServlet("/notifications")
public class NotificationServlet extends HttpServlet {

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    HttpSession session = req.getSession(false);
    Integer userId = session == null ? null : (Integer) session.getAttribute("userId");//day
    if (userId == null) {
      resp.sendRedirect(req.getContextPath() + "/login");
      return;
    }
    List<Notification> list = new ArrayList<>();
    try (Connection con = Database.getConnection()) {
      PreparedStatement ps = con.prepareStatement(
        "SELECT * FROM notifications WHERE user_id=? ORDER BY id DESC");
      ps.setInt(1, userId);
      ResultSet rs = ps.executeQuery();
      while (rs.next()) {
        Notification n = new Notification();
        n.setId(rs.getInt("id"));
        n.setUserId(rs.getInt("user_id"));
        n.setTitle(rs.getString("title"));
        n.setMessage(rs.getString("message"));
        n.setLink(rs.getString("link"));
        n.setRead(rs.getInt("is_read") == 1);
        n.setCreatedAt(rs.getTimestamp("created_at"));
        list.add(n);
      }
      rs.close(); ps.close();
      PreparedStatement ps2 = con.prepareStatement(
        "UPDATE notifications SET is_read=1 WHERE user_id=?");
      ps2.setInt(1, userId);
      ps2.executeUpdate();
      ps2.close();
    } catch (Exception e) {
      throw new ServletException(e);
    }
    req.setAttribute("notifications", list);
    req.getRequestDispatcher("/views/notifications.jsp").forward(req, resp);
  }
}