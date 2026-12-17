package controller;

import data.dao.Database;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    req.getRequestDispatcher("/views/login.jsp").forward(req, resp);//chixem
  }

  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    String email = req.getParameter("email");//day
    String password = req.getParameter("password");
    String remember = req.getParameter("remember");
    try (Connection con = Database.getConnection()) {
      PreparedStatement ps = con.prepareStatement("SELECT * FROM users WHERE email=? AND password=?");
      ps.setString(1, email);
      ps.setString(2, password);
      ResultSet rs = ps.executeQuery();
      if (rs.next()) {
        if ("Bi khoa".equals(rs.getString("status"))) {
          req.setAttribute("error", "Tài khoản đã bị khóa");
          req.getRequestDispatcher("/views/login.jsp").forward(req, resp);
          return;
        }
        HttpSession session = req.getSession();
        session.setAttribute("userId", rs.getInt("id"));
        session.setAttribute("userName", rs.getString("name"));
        session.setAttribute("userRole", rs.getString("role"));
        session.setMaxInactiveInterval(30 * 60);
        if (remember != null) {
          byte[] tokenBytes = new byte[32];
          new SecureRandom().nextBytes(tokenBytes);
          StringBuilder sb = new StringBuilder();
          for (byte b : tokenBytes) sb.append(String.format("%02x", b));
          String token = sb.toString();
          MessageDigest md = MessageDigest.getInstance("SHA-256");
          byte[] hash = md.digest(token.getBytes("UTF-8"));
          StringBuilder hb = new StringBuilder();
          for (byte b : hash) hb.append(String.format("%02x", b));
          PreparedStatement pt = con.prepareStatement(
            "INSERT INTO remember_tokens(user_id, token_hash, expires_at) VALUES(?, ?, DATE_ADD(NOW(), INTERVAL 7 DAY))");
          pt.setInt(1, rs.getInt("id"));
          pt.setString(2, hb.toString());
          pt.executeUpdate();
          Cookie cookie = new Cookie("remember_token", token);
          cookie.setMaxAge(7 * 24 * 60 * 60);
          cookie.setHttpOnly(true);
          cookie.setPath(req.getContextPath());
          resp.addCookie(cookie);
        }
        if ("Admin".equals(rs.getString("role"))) {
          resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
        } else {
          resp.sendRedirect(req.getContextPath() + "/home");
        }
      } else {
        req.setAttribute("error", "Sai email hoặc mật khẩu");
        req.getRequestDispatcher("/views/login.jsp").forward(req, resp);
      }
    } catch (Exception e) {
      throw new ServletException(e);
    }
  }
}