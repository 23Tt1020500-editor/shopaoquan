package controller;

import data.dao.Database;
import data.dao.NotificationHelper;
import data.dao.OrderHistory;
import java.io.IOException;
import java.sql.*;
import java.text.NumberFormat;
import java.util.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.Order;

@WebServlet("/admin/returns")
public class AdminReturnServlet extends HttpServlet {

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    HttpSession session = req.getSession(false);
    String role = session == null ? null : (String) session.getAttribute("userRole");
    if (!"Admin".equals(role)) {
      resp.sendRedirect(req.getContextPath() + "/login");
      return;
    }
    List<Order> list = new ArrayList<>();
    try (Connection con = Database.getConnection()) {
      PreparedStatement ps = con.prepareStatement(
        "SELECT * FROM orders WHERE status='Yêu cầu hoàn hàng' OR status='Đã hoàn tiền' ORDER BY id DESC");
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
    req.setAttribute("returns", list);
    req.getRequestDispatcher("/admin/returns.jsp").forward(req, resp);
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
    int orderId = Integer.parseInt(req.getParameter("orderId"));//day
    String action = req.getParameter("action");// a
    String adminNote = req.getParameter("adminNote");//
    int refundAmount = 0;
    try { refundAmount = Integer.parseInt(req.getParameter("refundAmount")); } catch (Exception e) {}//
    try (Connection con = Database.getConnection()) {
      String oldStatus = null;
      int customerId = 0;
      PreparedStatement ps0 = con.prepareStatement("SELECT status, user_id FROM orders WHERE id=?");
      ps0.setInt(1, orderId);
      ResultSet rs0 = ps0.executeQuery();
      if (rs0.next()) { oldStatus = rs0.getString("status"); customerId = rs0.getInt("user_id"); }
      rs0.close(); ps0.close();
      if (!"Yêu cầu hoàn hàng".equals(oldStatus)) {
        resp.sendRedirect(req.getContextPath() + "/admin/returns");
        return;
      }
      String refundStr = NumberFormat.getInstance(new Locale("vi", "VN")).format(refundAmount);
      if ("approve".equals(action)) {
        PreparedStatement ps = con.prepareStatement(
          "UPDATE orders SET status='Đã hoàn tiền', refund_amount=?, return_admin_note=? WHERE id=?");
        ps.setInt(1, refundAmount);
        ps.setString(2, adminNote);
        ps.setInt(3, orderId);
        ps.executeUpdate();
        ps.close();
        OrderHistory.log(con, orderId, oldStatus, "Đã hoàn tiền", adminName, adminNote);
        if (customerId > 0) {
          String msg = "Yêu cầu hoàn hàng của bạn đã được duyệt. Số tiền hoàn: " + refundStr + "đ."
            + (adminNote != null && !adminNote.isEmpty() ? " Ghi chú của shop: " + adminNote : "");
          NotificationHelper.create(con, customerId, "Hoàn hàng đơn #" + orderId + " đã được duyệt", msg, "/order-detail?id=" + orderId);
        }
      } else if ("reject".equals(action)) {
        PreparedStatement ps = con.prepareStatement(
          "UPDATE orders SET status='Đã giao', return_admin_note=? WHERE id=?");
        ps.setString(1, adminNote);
        ps.setInt(2, orderId);
        ps.executeUpdate();
        ps.close();
        OrderHistory.log(con, orderId, oldStatus, "Đã giao", adminName, adminNote);
        if (customerId > 0) {
          String msg = "Yêu cầu hoàn hàng của bạn đã bị từ chối."
            + (adminNote != null && !adminNote.isEmpty() ? " Ghi chú của shop: " + adminNote : "");
          NotificationHelper.create(con, customerId, "Hoàn hàng đơn #" + orderId + " bị từ chối", msg, "/order-detail?id=" + orderId);
        }
      }
    } catch (Exception e) {
      throw new ServletException(e);
    }
    resp.sendRedirect(req.getContextPath() + "/admin/returns?done=1");
  }
}