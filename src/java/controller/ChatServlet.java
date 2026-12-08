package controller;

import data.dao.Database;
import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.sql.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/chat")
@MultipartConfig(maxFileSize = 52428800)
public class ChatServlet extends HttpServlet {

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    resp.setContentType("text/plain; charset=UTF-8");
    HttpSession session = req.getSession(false);
    if (session == null || session.getAttribute("userId") == null) return;
    int userId = (Integer) session.getAttribute("userId");
    try (Connection con = Database.getConnection();
         PreparedStatement ps = con.prepareStatement(
           "SELECT sender, message, attachment, attachment_type FROM chat_messages WHERE user_id=? ORDER BY id")) {
      ps.setInt(1, userId);
      ResultSet rs = ps.executeQuery();
      while (rs.next()) {
        String line = rs.getString("sender") + ": " + rs.getString("message");
        String att = rs.getString("attachment");
        String type = rs.getString("attachment_type");
        if (att != null && !att.isEmpty()) {
          line += " ";
        }
        resp.getWriter().println(line);
      }
    } catch (Exception e) {
      throw new ServletException(e);
    }
  }

  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    req.setCharacterEncoding("UTF-8");
    HttpSession session = req.getSession(false);
    if (session == null || session.getAttribute("userId") == null) {
      resp.sendRedirect(req.getContextPath() + "/login");
      return;
    }
    int userId = (Integer) session.getAttribute("userId");
    String message = req.getParameter("message");
    if (message == null) message = "";
    String productName = req.getParameter("productName");
    if (productName == null) productName = "";
    String fileName = null;
    String fileType = null;
    try {
      Part filePart = req.getPart("chatFile");
      if (filePart != null && filePart.getSize() > 0) {
        String submitted = Paths.get(filePart.getSubmittedFileName()).getFileName().toString();
        String ct = filePart.getContentType();
        if (ct != null && (ct.startsWith("image/") || ct.startsWith("video/"))) {
          String dir = getServletContext().getRealPath("/assets/chat");
          new File(dir).mkdirs();
          fileName = System.currentTimeMillis() + "_" + submitted;
          fileType = ct.startsWith("image/") ? "image" : "video";
          filePart.write(dir + File.separator + fileName);
        }
      }
    } catch (Exception e) {
    }
    if (!message.trim().isEmpty() || fileName != null) {
      try (Connection con = Database.getConnection();
           PreparedStatement ps = con.prepareStatement(
             "INSERT INTO chat_messages(user_id, sender, message, product_name, attachment, attachment_type) VALUES(?, 'Khach', ?, ?, ?, ?)")) {
        ps.setInt(1, userId);
        ps.setString(2, message);
        ps.setString(3, productName);
        ps.setString(4, fileName);
        ps.setString(5, fileType);
        ps.executeUpdate();
      } catch (Exception e) {
        throw new ServletException(e);
      }
    }
    String back = req.getHeader("Referer");
    if (back == null || back.isEmpty()) back = req.getContextPath() + "/home";
    resp.sendRedirect(back);
  }
}