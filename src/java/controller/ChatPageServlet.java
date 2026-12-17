package controller;

import data.dao.Database;
import java.io.IOException;
import java.sql.*;
import java.util.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/chat-page")
public class ChatPageServlet extends HttpServlet {

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    HttpSession session = req.getSession(false);
    if (session == null || session.getAttribute("userId") == null) {
      resp.sendRedirect(req.getContextPath() + "/login");
      return;
    }
    int userId = (Integer) session.getAttribute("userId");//day
    List<String[]> messages = new ArrayList<>();
    try (Connection con = Database.getConnection();
         PreparedStatement ps = con.prepareStatement(
           "SELECT sender, message, attachment, attachment_type FROM chat_messages WHERE user_id=? ORDER BY id")) {
      ps.setInt(1, userId);
      ResultSet rs = ps.executeQuery();
      while (rs.next()) {
        messages.add(new String[]{
          rs.getString("sender"),
          rs.getString("message") == null ? "" : rs.getString("message"),
          rs.getString("attachment"),
          rs.getString("attachment_type")
        });
      }
    } catch (Exception e) {
      throw new ServletException(e);
    }
    req.setAttribute("messages", messages);
    req.setAttribute("categories", loadCategories());
    req.getRequestDispatcher("/views/chat.jsp").forward(req, resp);
  }

  private List<model.Category> loadCategories() {
    List<model.Category> list = new ArrayList<>();
    try (Connection con = Database.getConnection();
         Statement st = con.createStatement();
         ResultSet rs = st.executeQuery("SELECT * FROM categories ORDER BY id")) {
      while (rs.next()) list.add(new model.Category(rs.getInt("id"), rs.getString("name")));
    } catch (Exception e) {
    }
    return list;
  }
}