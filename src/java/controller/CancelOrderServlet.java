package controller;

import data.dao.Database;
import java.io.IOException;
import java.sql.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/cancel-order")
public class CancelOrderServlet extends HttpServlet {
  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    HttpSession session = req.getSession(false);
    Integer userId = session != null ? (Integer) session.getAttribute("userId") : null;
    int id = 0;
    try { id = Integer.parseInt(req.getParameter("id")); } catch (Exception ignored) {}//day
    try (Connection con = Database.getConnection()) {
      PreparedStatement ps = con.prepareStatement(
        "UPDATE orders SET status='Đã hủy' WHERE id=? AND user_id=? AND status='Chờ xác nhận'");
      ps.setInt(1, id);
      if (userId == null) ps.setNull(2, Types.INTEGER);
      else ps.setInt(2, userId);
      ps.executeUpdate();
      resp.sendRedirect(req.getContextPath() + "/my-orders");
    } catch (Exception e) {
      throw new ServletException(e);
    }
  }
}