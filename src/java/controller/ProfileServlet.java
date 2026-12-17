package controller;

import data.dao.Database;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
    HttpSession session = req.getSession(false);
    if (session == null || session.getAttribute("userId") == null) {
      resp.sendRedirect(req.getContextPath() + "/login");
      return;
    }
    int userId = (Integer) session.getAttribute("userId");
    try (Connection c = Database.getConnection()) {
      try (PreparedStatement p = c.prepareStatement("SELECT id, name, email, phone, role, status FROM users WHERE id=?")) {
        p.setInt(1, userId);
        try (ResultSet r = p.executeQuery()) {
          if (r.next()) {
            req.setAttribute("profileName", r.getString("name"));
            req.setAttribute("profileEmail", r.getString("email"));
            req.setAttribute("profilePhone", r.getString("phone"));
            req.setAttribute("profileRole", r.getString("role"));
            req.setAttribute("profileStatus", r.getString("status"));
          }
        }
      }
      try (PreparedStatement p = c.prepareStatement("SELECT id, name, phone, address FROM addresses WHERE user_id=? ORDER BY is_default DESC, id DESC LIMIT 1")) {
        p.setInt(1, userId);
        try (ResultSet r = p.executeQuery()) {
          if (r.next()) {
            req.setAttribute("addrId", r.getInt("id"));
            req.setAttribute("addrName", r.getString("name"));
            req.setAttribute("addrPhone", r.getString("phone"));
            req.setAttribute("addrText", r.getString("address"));
          }
        }
      }
      try (PreparedStatement p = c.prepareStatement("SELECT COUNT(*) AS cnt, COALESCE(SUM(total),0) AS tot FROM orders WHERE user_id=? AND status='Đã giao'")) {
        p.setInt(1, userId);
        try (ResultSet r = p.executeQuery()) {
          if (r.next()) {
            req.setAttribute("orderCount", r.getInt("cnt"));
            req.setAttribute("orderTotal", r.getLong("tot"));
          }
        }
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
    req.getRequestDispatcher("/views/profile.jsp").forward(req, resp);
  }

  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
    req.setCharacterEncoding("UTF-8");
    HttpSession session = req.getSession(false);
    if (session == null || session.getAttribute("userId") == null) {
      resp.sendRedirect(req.getContextPath() + "/login");
      return;
    }
    int userId = (Integer) session.getAttribute("userId");
    String action = req.getParameter("action");
    if (action == null) action = "profile";

    try (Connection c = Database.getConnection()) {
      if ("address".equals(action)) {
        String name = trim(req.getParameter("addrName"));//luuten
        String phone = trim(req.getParameter("addrPhone"));//so
        String addr = trim(req.getParameter("addrText"));//nhandcgiaohang
        String addrIdStr = req.getParameter("addrId");//nhaniddcdaluu
        if (addr.isEmpty()) {
          resp.sendRedirect(req.getContextPath() + "/profile?err=addrempty");
          return;
        }
        if (addrIdStr != null && !addrIdStr.isEmpty()) {
          try (PreparedStatement p = c.prepareStatement("UPDATE addresses SET name=?, phone=?, address=? WHERE id=? AND user_id=?")) {
            p.setString(1, name);
            p.setString(2, phone);
            p.setString(3, addr);
            p.setInt(4, Integer.parseInt(addrIdStr));
            p.setInt(5, userId);
            p.executeUpdate();
          }
        } else {
          try (PreparedStatement p = c.prepareStatement("INSERT INTO addresses(user_id, name, phone, address, is_default) VALUES(?,?,?,?,1)")) {
            p.setInt(1, userId);
            p.setString(2, name);
            p.setString(3, phone);
            p.setString(4, addr);
            p.executeUpdate();
          }
        }
        resp.sendRedirect(req.getContextPath() + "/profile?done=addr");
        return;
      }

      if ("password".equals(action)) {
        String cur = req.getParameter("currentPass");
        String nw = req.getParameter("newPass");
        String cf = req.getParameter("confirmPass");
        if (cur == null) cur = "";
        if (nw == null) nw = "";
        if (cf == null) cf = "";
        if (nw.isEmpty() || !nw.equals(cf)) {
          resp.sendRedirect(req.getContextPath() + "/profile?err=passmismatch");
          return;
        }
        String stored = null;
        try (PreparedStatement p = c.prepareStatement("SELECT password FROM users WHERE id=?")) {
          p.setInt(1, userId);
          try (ResultSet r = p.executeQuery()) {
            if (r.next()) stored = r.getString("password");
          }
        }
        if (stored == null || !stored.equals(cur)) {
          resp.sendRedirect(req.getContextPath() + "/profile?err=wrongpass");
          return;
        }
        try (PreparedStatement p = c.prepareStatement("UPDATE users SET password=? WHERE id=?")) {
          p.setString(1, nw);
          p.setInt(2, userId);
          p.executeUpdate();
        }
        try (PreparedStatement p = c.prepareStatement("DELETE FROM remember_tokens WHERE user_id=?")) {
          p.setInt(1, userId);
          p.executeUpdate();
        } catch (Exception ignore) {}
        resp.sendRedirect(req.getContextPath() + "/profile?done=pass");
        return;
      }

      String name = trim(req.getParameter("name"));
      String phone = trim(req.getParameter("phone"));
      if (name.isEmpty()) {
        resp.sendRedirect(req.getContextPath() + "/profile?err=empty");
        return;
      }
      try (PreparedStatement p = c.prepareStatement("UPDATE users SET name=?, phone=? WHERE id=?")) {
        p.setString(1, name);
        p.setString(2, phone);
        p.setInt(3, userId);
        p.executeUpdate();
      }
      session.setAttribute("userName", name);
      resp.sendRedirect(req.getContextPath() + "/profile?done=1");
    } catch (Exception e) {
      e.printStackTrace();
      resp.sendRedirect(req.getContextPath() + "/profile?err=server");
    }
  }

  private static String trim(String s) {
    return s == null ? "" : s.trim();
  }
}