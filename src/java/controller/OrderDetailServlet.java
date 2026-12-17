package controller;

import data.dao.Database;
import java.io.IOException;
import java.sql.*;
import java.util.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.Order;
import model.OrderDetail;

@WebServlet("/order-detail")
public class OrderDetailServlet extends HttpServlet {

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    HttpSession session = req.getSession(false);
    Integer userId = session == null ? null : (Integer) session.getAttribute("userId");
    String role = session == null ? null : (String) session.getAttribute("userRole");
    boolean isAdmin = "Admin".equals(role);
    if (userId == null && !isAdmin) {
      resp.sendRedirect(req.getContextPath() + "/login");
      return;
    }
    String id = req.getParameter("id");//day
    Order order = null;
    List<OrderDetail> details = new ArrayList<>();
    try (Connection con = Database.getConnection()) {
      String sql = isAdmin
        ? "SELECT * FROM orders WHERE id=?"
        : "SELECT * FROM orders WHERE id=? AND user_id=?";
      PreparedStatement ps = con.prepareStatement(sql);
      ps.setInt(1, Integer.parseInt(id));
      if (!isAdmin) ps.setInt(2, userId);
      ResultSet rs = ps.executeQuery();
      if (rs.next()) {
        order = new Order();
        order.setId(rs.getInt("id"));
        order.setName(rs.getString("name"));
        order.setPhone(rs.getString("phone"));
        order.setAddress(rs.getString("address"));
        order.setPaymentMethod(rs.getString("payment_method"));
        order.setStatus(rs.getString("status"));
        order.setTotal(rs.getInt("total"));
        order.setCreatedAt(rs.getTimestamp("created_at"));
        order.setReturnReason(rs.getString("return_reason"));
        order.setReturnBank(rs.getString("return_bank"));
        order.setReturnAccount(rs.getString("return_account"));
        order.setReturnImage(rs.getString("return_image"));
        order.setReturnVideo(rs.getString("return_video"));
        order.setRefundAmount(rs.getInt("refund_amount"));
        order.setReturnAdminNote(rs.getString("return_admin_note"));
      }
      if (order != null) {
        PreparedStatement ps2 = con.prepareStatement(
          "SELECT * FROM order_details WHERE order_id=?");
        ps2.setInt(1, order.getId());
        ResultSet rd = ps2.executeQuery();
        while (rd.next()) {
          OrderDetail d = new OrderDetail();
          d.setProductId(rd.getInt("product_id"));
          d.setProductName(rd.getString("product_name"));
          d.setSize(rd.getString("size"));
          d.setPrice(rd.getInt("price"));
          d.setQty(rd.getInt("qty"));
          details.add(d);
        }
      }
    } catch (Exception e) {
      throw new ServletException(e);
    }
    req.setAttribute("order", order);
    req.setAttribute("details", details);
    req.getRequestDispatcher("/views/order-detail.jsp").forward(req, resp);
  }
}