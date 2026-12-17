package controller;

import data.dao.Database;
import data.dao.NotificationHelper;
import data.dao.OrderHistory;
import java.io.IOException;
import java.sql.*;
import java.util.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.Order;

@WebServlet("/admin/orders")
public class AdminOrderServlet extends HttpServlet {

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    HttpSession session = req.getSession(false);
    String role = session == null ? null : (String) session.getAttribute("userRole");
    if (!"Admin".equals(role)) {
      resp.sendRedirect(req.getContextPath() + "/login");
      return;
    }
    String filterStatus = req.getParameter("status");//day
    String filterDate = req.getParameter("date");
    String filterCode = req.getParameter("code");
    List<Order> list = new ArrayList<>();
    try (Connection con = Database.getConnection()) {
      StringBuilder sql = new StringBuilder("SELECT * FROM orders WHERE 1=1");
      List<Object> params = new ArrayList<>();
      if (filterStatus != null && !filterStatus.isEmpty()) {
        sql.append(" AND status=?");
        params.add(filterStatus);
      }
      if (filterDate != null && !filterDate.isEmpty()) {
        sql.append(" AND DATE(created_at)=?");
        params.add(filterDate);
      }
      if (filterCode != null && !filterCode.isEmpty()) {
        sql.append(" AND id=?");
        try { params.add(Integer.parseInt(filterCode)); } catch (Exception e) { params.add(-1); }
      }
      sql.append(" ORDER BY id DESC");
      PreparedStatement ps = con.prepareStatement(sql.toString());
      for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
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
        o.setReturnReason(rs.getString("return_reason"));
        o.setReturnBank(rs.getString("return_bank"));
        o.setReturnAccount(rs.getString("return_account"));
        o.setReturnImage(rs.getString("return_image"));
        o.setReturnVideo(rs.getString("return_video"));
        o.setRefundAmount(rs.getInt("refund_amount"));
        o.setReturnAdminNote(rs.getString("return_admin_note"));
        list.add(o);
      }
      rs.close(); ps.close();
    } catch (Exception e) {
      throw new ServletException(e);
    }
    req.setAttribute("orders", list);
    req.setAttribute("filterStatus", filterStatus == null ? "" : filterStatus);
    req.setAttribute("filterDate", filterDate == null ? "" : filterDate);
    req.setAttribute("filterCode", filterCode == null ? "" : filterCode);
    req.getRequestDispatcher("/admin/orders.jsp").forward(req, resp);
  }

  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    req.setCharacterEncoding("UTF-8");
    HttpSession session = req.getSession(false);
    String role = session == null ? null : (String) session.getAttribute("userRole");
    if (!"Admin".equals(role)) {
      resp.sendRedirect(req.getContextPath() + "/login");
      return;
    }
    String adminName = session.getAttribute("userName") == null ? "Admin" : (String) session.getAttribute("userName");
    int orderId = Integer.parseInt(req.getParameter("orderId"));
    String newStatus = req.getParameter("status");//day
    String reason = req.getParameter("reason");//day
    try (Connection con = Database.getConnection()) {
      String oldStatus = null;
      int customerId = 0;
      PreparedStatement ps0 = con.prepareStatement("SELECT status, user_id FROM orders WHERE id=?");
      ps0.setInt(1, orderId);
      ResultSet rs0 = ps0.executeQuery();
      if (rs0.next()) { oldStatus = rs0.getString("status"); customerId = rs0.getInt("user_id"); }
      rs0.close(); ps0.close();
      if ("Đã hủy".equals(newStatus)) {
        PreparedStatement ps = con.prepareStatement("UPDATE orders SET status=?, cancel_reason=? WHERE id=?");
        ps.setString(1, newStatus);
        ps.setString(2, reason);
        ps.setInt(3, orderId);
        ps.executeUpdate();
        ps.close();
      } else {
        PreparedStatement ps = con.prepareStatement("UPDATE orders SET status=? WHERE id=?");
        ps.setString(1, newStatus);
        ps.setInt(2, orderId);
        ps.executeUpdate();
        ps.close();
      }
      if (oldStatus != null && !oldStatus.equals(newStatus)) {
        OrderHistory.log(con, orderId, oldStatus, newStatus, adminName, reason);
        if (customerId > 0) {
          String notiMsg = "Đã hủy".equals(newStatus)
            ? "Đơn hàng của bạn đã bị hủy." + (reason != null && !reason.isEmpty() ? " Lý do: " + reason : "")
            : "Đơn hàng của bạn đã chuyển sang trạng thái: " + newStatus + ".";
          NotificationHelper.create(con, customerId, "Đơn hàng #" + orderId + " đã cập nhật", notiMsg, "/order-detail?id=" + orderId);
        }
      }
    } catch (Exception e) {
      throw new ServletException(e);
    }
    resp.sendRedirect(req.getContextPath() + "/admin/orders?done=1");
  }
}