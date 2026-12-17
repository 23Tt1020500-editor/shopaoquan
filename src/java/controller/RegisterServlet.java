package controller;

import data.dao.Database;
import java.io.IOException;
import java.sql.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    req.getRequestDispatcher("/views/register.jsp").forward(req, resp);//chixem
  }

  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    req.setCharacterEncoding("UTF-8");
    String name = req.getParameter("name");//day
    String email = req.getParameter("email");
    String phone = req.getParameter("phone");
    String password = req.getParameter("password");
    try (Connection con = Database.getConnection()) {
      PreparedStatement check = con.prepareStatement("SELECT id FROM users WHERE email=?");
      check.setString(1, email);
      if (check.executeQuery().next()) {
        req.setAttribute("error", "Email này đã được đăng ký rồi.");
        req.getRequestDispatcher("/views/register.jsp").forward(req, resp);
        return;
      }
      PreparedStatement ps = con.prepareStatement(
        "INSERT INTO users(name, email, phone, password, role, status) VALUES(?, ?, ?, ?, 'Khach', 'Hoat dong')",
        Statement.RETURN_GENERATED_KEYS);
      ps.setString(1, name);
      ps.setString(2, email);
      ps.setString(3, phone);
      ps.setString(4, password);
      ps.executeUpdate();
      ResultSet keys = ps.getGeneratedKeys();
      if (keys.next()) {
        int newUserId = keys.getInt(1);
        PreparedStatement pv = con.prepareStatement(
          "INSERT INTO user_vouchers(user_id, voucher_code) VALUES(?, 'CHAOMOI20')");
        pv.setInt(1, newUserId);
        pv.executeUpdate();
      }
      resp.sendRedirect(req.getContextPath() + "/login");
    } catch (Exception e) {
      throw new ServletException(e);
    }
  }
}