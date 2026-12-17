package controller;

import data.dao.Database;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.*;
import java.util.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.ChatMessage;

@WebServlet("/admin/chat")
@MultipartConfig(maxFileSize = 52428800)
public class AdminChatServlet extends HttpServlet {

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    HttpSession session = req.getSession(false);
    String role = session == null ? null : (String) session.getAttribute("userRole");
    if (!"Admin".equals(role)) {
      resp.sendRedirect(req.getContextPath() + "/login");
      return;
    }
    String userIdParam = req.getParameter("userId");//day
    Integer selectedUserId = null;
    try { if (userIdParam != null) selectedUserId = Integer.parseInt(userIdParam); } catch (Exception e) {}
    List<Map<String, Object>> customers = new ArrayList<>();
    List<ChatMessage> messages = new ArrayList<>();
    String selectedName = null;
    try (Connection con = Database.getConnection()) {
      PreparedStatement ps = con.prepareStatement(
        "SELECT u.id, u.name, SUM(CASE WHEN c.is_read=0 AND c.sender='Khach' THEN 1 ELSE 0 END) AS unread, MAX(c.created_at) AS last_msg " +
        "FROM users u JOIN chat_messages c ON c.user_id = u.id " +
        "GROUP BY u.id, u.name ORDER BY last_msg DESC");
      ResultSet rs = ps.executeQuery();
      while (rs.next()) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", rs.getInt("id"));
        m.put("name", rs.getString("name"));
        m.put("unread", rs.getInt("unread"));
        customers.add(m);
      }
      rs.close(); ps.close();
      if (selectedUserId == null && !customers.isEmpty()) {
        selectedUserId = (Integer) customers.get(0).get("id");
      }
      if (selectedUserId != null) {
        PreparedStatement ps2 = con.prepareStatement("SELECT name FROM users WHERE id=?");
        ps2.setInt(1, selectedUserId);
        ResultSet r2 = ps2.executeQuery();
        if (r2.next()) selectedName = r2.getString("name");
        r2.close(); ps2.close();
        PreparedStatement ps3 = con.prepareStatement(
          "SELECT * FROM chat_messages WHERE user_id=? ORDER BY created_at");
        ps3.setInt(1, selectedUserId);
        ResultSet r3 = ps3.executeQuery();
        while (r3.next()) {
          ChatMessage cm = new ChatMessage();
          cm.setId(r3.getInt("id"));
          cm.setUserId(r3.getInt("user_id"));
          cm.setSender(r3.getString("sender"));
          cm.setMessage(r3.getString("message"));
          cm.setProductName(r3.getString("product_name"));
          cm.setAttachment(r3.getString("attachment"));
          cm.setAttachmentType(r3.getString("attachment_type"));
          cm.setCreatedAt(r3.getTimestamp("created_at"));
          cm.setRead(r3.getInt("is_read") == 1);
          messages.add(cm);
        }
        r3.close(); ps3.close();
        PreparedStatement ps4 = con.prepareStatement(
          "UPDATE chat_messages SET is_read=1 WHERE user_id=? AND sender='Khach'");
        ps4.setInt(1, selectedUserId);
        ps4.executeUpdate();
        ps4.close();
      }
    } catch (Exception e) {
      throw new ServletException(e);
    }
    req.setAttribute("customers", customers);
    req.setAttribute("messages", messages);
    req.setAttribute("selectedUserId", selectedUserId);
    req.setAttribute("selectedName", selectedName);
    req.getRequestDispatcher("/admin/chat.jsp").forward(req, resp);
  }

  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    req.setCharacterEncoding("UTF-8");
    HttpSession session = req.getSession(false);
    String role = session == null ? null : (String) session.getAttribute("userRole");
    if (!"Admin".equals(role)) {
      resp.sendRedirect(req.getContextPath() + "/login");
      return;
    }
    int userId = Integer.parseInt(req.getParameter("userId"));//day
    String message = req.getParameter("message");//day
    String fileName = null;
    String fileType = null;
    try {
      Part filePart = req.getPart("chatFile");
      if (filePart != null && filePart.getSize() > 0) {
        fileName = filePart.getSubmittedFileName();
        String ct = filePart.getContentType();
        fileType = (ct != null && ct.startsWith("video")) ? "video" : "image";
        String uploadDir = getServletContext().getRealPath("/assets/chat");
        File dir = new File(uploadDir);
        if (!dir.exists()) dir.mkdirs();
        try (InputStream in = filePart.getInputStream()) {
          Files.copy(in, new File(dir, fileName).toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
      }
    } catch (Exception e) {}
    try (Connection con = Database.getConnection()) {
      PreparedStatement ps = con.prepareStatement(
        "INSERT INTO chat_messages (user_id, sender, message, attachment, attachment_type) VALUES (?,?,?,?,?)");
      ps.setInt(1, userId);
      ps.setString(2, "Admin");
      ps.setString(3, message == null ? "" : message);
      ps.setString(4, fileName);
      ps.setString(5, fileType);
      ps.executeUpdate();
      ps.close();
    } catch (Exception e) {
      throw new ServletException(e);
    }
    resp.sendRedirect(req.getContextPath() + "/admin/chat?userId=" + userId);
  }
}