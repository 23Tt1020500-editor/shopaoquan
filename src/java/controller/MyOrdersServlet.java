package controller;

import data.dao.Database;
import java.io.IOException;
import java.sql.*;
import java.util.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.Order;

@WebServlet("/my-orders")
public class MyOrdersServlet extends HttpServlet {
  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    HttpSession session = req.getSession(false);
    Integer userId = session != null ? (Integer) session.getAttribute("userId") : null;//day
    List<Order> orders = new ArrayList<>();
    try (Connection con = Database.getConnection()) {
      PreparedStatement ps = con.prepareStatement(
        "SELECT * FROM orders WHERE user_id=? ORDER BY id DESC");
      if (userId == null) ps.setNull(1, Types.INTEGER);
      else ps.setInt(1, userId);
      ResultSet rs = ps.executeQuery();
      while (rs.next()) {
        Order o = new Order();
        o.setId(rs.getInt("id"));
        o.setName(rs.getString("name"));
        o.setPhone(rs.getString("phone"));
        o.setAddress(rs.getString("address"));
        o.setPaymentMethod(rs.getString("payment_method"));
        o.setStatus(rs.getString("status"));
        o.setTotal(rs.getInt("total"));
        o.setCreatedAt(rs.getTimestamp("created_at"));
        orders.add(o);
      }
    } catch (Exception e) {
      throw new ServletException(e);
    }
    req.setAttribute("orders", orders);
    req.getRequestDispatcher("/views/orders.jsp").forward(req, resp);
  }
}