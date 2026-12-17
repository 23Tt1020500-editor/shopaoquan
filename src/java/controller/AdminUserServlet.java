package controller;

import data.dao.Database;
import java.io.IOException;
import java.sql.*;
import java.util.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.User;

@WebServlet("/admin/users")
public class AdminUserServlet extends HttpServlet {
  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    String action = req.getParameter("action");//day
    String id = req.getParameter("id");//day
    HttpSession session = req.getSession(false);
    Integer adminId = session != null ? (Integer) session.getAttribute("userId") : null;
    if (action != null && id != null) {
      int uid = Integer.parseInt(id);
      if (adminId != null && adminId == uid) {
        resp.sendRedirect(req.getContextPath() + "/admin/users?error=self");
        return;
      }
      try (Connection con = Database.getConnection()) {
        if ("setrole".equals(action)) {
          String newRole = req.getParameter("role");
          PreparedStatement ps = con.prepareStatement("UPDATE users SET role=? WHERE id=?");
          ps.setString(1, newRole);
          ps.setInt(2, uid);
          ps.executeUpdate();
        } else if ("role".equals(action)) {
          PreparedStatement ps = con.prepareStatement(
            "UPDATE users SET role = CASE WHEN role='Admin' THEN 'Khach' ELSE 'Admin' END WHERE id=?");
          ps.setInt(1, uid);
          ps.executeUpdate();
        } else if ("lock".equals(action)) {
          PreparedStatement pq = con.prepareStatement("SELECT status FROM users WHERE id=?");
          pq.setInt(1, uid);
          ResultSet rq = pq.executeQuery();
          boolean wasLocked = rq.next() && "Bi khoa".equals(rq.getString("status"));
          PreparedStatement ps = con.prepareStatement(
            "UPDATE users SET status = CASE WHEN status='Bi khoa' THEN 'Hoat dong' ELSE 'Bi khoa' END WHERE id=?");
          ps.setInt(1, uid);
          ps.executeUpdate();
          resp.sendRedirect(req.getContextPath() + "/admin/users?done=" + (wasLocked ? "unlocked" : "locked"));
          return;
        } else if ("delete".equals(action)) {
          try {
            PreparedStatement ps = con.prepareStatement("DELETE FROM users WHERE id=?");
            ps.setInt(1, uid);
            ps.executeUpdate();
          } catch (SQLException e) {
            PreparedStatement ps = con.prepareStatement("UPDATE users SET status='Bi khoa' WHERE id=?");
            ps.setInt(1, uid);
            ps.executeUpdate();
          }
        }
      } catch (Exception e) {
        throw new ServletException(e);
      }
      resp.sendRedirect(req.getContextPath() + "/admin/users?done=1");
      return;
    }
    String q = req.getParameter("q");
    List<User> users = new ArrayList<>();
    try (Connection con = Database.getConnection()) {
      PreparedStatement ps;
      if (q != null && !q.trim().isEmpty()) {
        ps = con.prepareStatement("SELECT * FROM users WHERE name LIKE ? OR email LIKE ? ORDER BY id");
        ps.setString(1, "%" + q + "%");
        ps.setString(2, "%" + q + "%");
      } else {
        ps = con.prepareStatement("SELECT * FROM users ORDER BY id");
      }
      ResultSet rs = ps.executeQuery();
      while (rs.next()) {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setName(rs.getString("name"));
        u.setEmail(rs.getString("email"));
        u.setPhone(rs.getString("phone"));
        u.setRole(rs.getString("role"));
        u.setStatus(rs.getString("status"));
        users.add(u);
      }
    } catch (Exception e) {
      throw new ServletException(e);
    }
    req.setAttribute("users", users);
    req.getRequestDispatcher("/admin/users.jsp").forward(req, resp);
  }
}