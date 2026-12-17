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

@WebServlet("/forgot-password")
public class ForgotPasswordServlet extends HttpServlet {

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
    req.getRequestDispatcher("/views/forgot-password.jsp").forward(req, resp);//chixem
  }

  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
    req.setCharacterEncoding("UTF-8");
    String action = req.getParameter("action");
    if (action == null) action = "verify";

    if ("reset".equals(action)) {
      String email = req.getParameter("email");//day
      String nw = req.getParameter("newPass");
      String cf = req.getParameter("confirmPass");
      if (email == null) email = "";
      if (nw == null) nw = "";
      if (cf == null) cf = "";
      email = email.trim();
      if (nw.isEmpty() || !nw.equals(cf)) {
        req.setAttribute("resetEmail", email);
        req.setAttribute("err", "passmismatch");
        req.getRequestDispatcher("/views/forgot-password.jsp").forward(req, resp);
        return;
      }
      try (Connection c = Database.getConnection()) {
        int userId = -1;
        try (PreparedStatement p = c.prepareStatement("SELECT id FROM users WHERE email=?")) {
          p.setString(1, email);
          try (ResultSet r = p.executeQuery()) {
            if (r.next()) userId = r.getInt("id");
          }
        }
        if (userId == -1) {
          resp.sendRedirect(req.getContextPath() + "/forgot-password?err=notfound");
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
      } catch (Exception e) {
        e.printStackTrace();
      }
      resp.sendRedirect(req.getContextPath() + "/login?reset=1");
      return;
    }

    String email = req.getParameter("email");
    if (email == null) email = "";
    email = email.trim();
    boolean exists = false;
    try (Connection c = Database.getConnection();
         PreparedStatement p = c.prepareStatement("SELECT id FROM users WHERE email=?")) {
      p.setString(1, email);
      try (ResultSet r = p.executeQuery()) {
        if (r.next()) exists = true;
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
    if (!exists) {
      resp.sendRedirect(req.getContextPath() + "/forgot-password?err=notfound");
      return;
    }
    req.setAttribute("resetEmail", email);
    req.getRequestDispatcher("/views/forgot-password.jsp").forward(req, resp);
  }
}