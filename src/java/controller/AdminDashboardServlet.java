package controller;

import data.dao.Database;
import java.io.IOException;
import java.sql.*;
import java.util.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.Order;

@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    HttpSession session = req.getSession(false);
    String role = session == null ? null : (String) session.getAttribute("userRole");
    if (!"Admin".equals(role)) {
      resp.sendRedirect(req.getContextPath() + "/login");
      return;
    }
    int totalRevenue = 0;
    int orderCount = 0;
    int productCount = 0;
    int userCount = 0;
    int pendingCount = 0;
    int shippingCount = 0;
    int returnCount = 0;
    List<Order> recent = new ArrayList<>();
    try (Connection con = Database.getConnection()) {
      PreparedStatement p1 = con.prepareStatement("SELECT COALESCE(SUM(total),0) FROM orders WHERE status='Đã giao'");
      ResultSet r1 = p1.executeQuery();
      if (r1.next()) totalRevenue = r1.getInt(1);
      r1.close(); p1.close();
      PreparedStatement p2 = con.prepareStatement("SELECT COUNT(*) FROM orders");
      ResultSet r2 = p2.executeQuery();
      if (r2.next()) orderCount = r2.getInt(1);
      r2.close(); p2.close();
      PreparedStatement p3 = con.prepareStatement("SELECT COUNT(*) FROM products");
      ResultSet r3 = p3.executeQuery();
      if (r3.next()) productCount = r3.getInt(1);
      r3.close(); p3.close();
      PreparedStatement p4 = con.prepareStatement("SELECT COUNT(*) FROM users");
      ResultSet r4 = p4.executeQuery();
      if (r4.next()) userCount = r4.getInt(1);
      r4.close(); p4.close();
      PreparedStatement p5 = con.prepareStatement("SELECT COUNT(*) FROM orders WHERE status='Chờ xác nhận'");
      ResultSet r5 = p5.executeQuery();
      if (r5.next()) pendingCount = r5.getInt(1);
      r5.close(); p5.close();
      PreparedStatement p6 = con.prepareStatement("SELECT COUNT(*) FROM orders WHERE status='Đang giao'");
      ResultSet r6 = p6.executeQuery();
      if (r6.next()) shippingCount = r6.getInt(1);
      r6.close(); p6.close();
      PreparedStatement p7 = con.prepareStatement("SELECT COUNT(*) FROM orders WHERE status='Yêu cầu hoàn hàng'");
      ResultSet r7 = p7.executeQuery();
      if (r7.next()) returnCount = r7.getInt(1);
      r7.close(); p7.close();
      PreparedStatement p8 = con.prepareStatement("SELECT * FROM orders ORDER BY id DESC LIMIT 5");
      ResultSet r8 = p8.executeQuery();
      while (r8.next()) {
        Order o = new Order();
        o.setId(r8.getInt("id"));
        o.setName(r8.getString("name"));
        o.setPhone(r8.getString("phone"));
        o.setAddress(r8.getString("address"));
        o.setPaymentMethod(r8.getString("payment_method"));
        o.setStatus(r8.getString("status"));
        o.setTotal(r8.getInt("total"));
        o.setCreatedAt(r8.getTimestamp("created_at"));
        recent.add(o);
      }
      r8.close(); p8.close();
    } catch (Exception e) {
      throw new ServletException(e);
    }
    req.setAttribute("totalRevenue", totalRevenue);
    req.setAttribute("orderCount", orderCount);
    req.setAttribute("productCount", productCount);
    req.setAttribute("userCount", userCount);
    req.setAttribute("pendingCount", pendingCount);
    req.setAttribute("shippingCount", shippingCount);
    req.setAttribute("returnCount", returnCount);
    req.setAttribute("recentOrders", recent);
    req.getRequestDispatcher("/admin/dashboard.jsp").forward(req, resp);
  }
}