package controller;

import data.dao.Database;
import data.dao.NotificationHelper;
import data.dao.OrderHistory;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.*;
import java.util.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.Shipment;

@WebServlet("/admin/shipments")
@MultipartConfig(maxFileSize = 52428800)
public class AdminShipmentServlet extends HttpServlet {

  private static final String[] CARRIERS = {
    "Giao hàng nhanh", "Giao hàng tiết kiệm", "Viettel Post",
    "J&T Express", "Ninja Van", "Best Express", "Tự giao"
  };

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    HttpSession session = req.getSession(false);
    String role = session == null ? null : (String) session.getAttribute("userRole");
    if (!"Admin".equals(role)) {
      resp.sendRedirect(req.getContextPath() + "/login");
      return;
    }
    List<Shipment> list = new ArrayList<>();
    try (Connection con = Database.getConnection()) {
      PreparedStatement ps = con.prepareStatement(
        "SELECT o.id AS order_id, o.name, o.phone, o.address, o.status AS order_status, o.total, " +
        "s.carrier, s.tracking_code, s.status, s.fail_reason, s.proof_image, s.updated_at " +
        "FROM orders o LEFT JOIN shipments s ON s.order_id = o.id ORDER BY o.id DESC");
      ResultSet rs = ps.executeQuery();
      while (rs.next()) {
        Shipment s = new Shipment();
        s.setOrderId(rs.getInt("order_id"));
        s.setCustomerName(rs.getString("name"));
        s.setPhone(rs.getString("phone"));
        s.setAddress(rs.getString("address"));
        s.setOrderStatus(rs.getString("order_status"));
        s.setTotal(rs.getInt("total"));
        s.setCarrier(rs.getString("carrier"));
        s.setTrackingCode(rs.getString("tracking_code"));
        s.setStatus(rs.getString("status"));
        s.setFailReason(rs.getString("fail_reason"));
        s.setProofImage(rs.getString("proof_image"));
        s.setUpdatedAt(rs.getTimestamp("updated_at"));
        list.add(s);
      }
      rs.close(); ps.close();
    } catch (Exception e) {
      throw new ServletException(e);
    }
    req.setAttribute("shipments", list);
    req.setAttribute("carriers", CARRIERS);
    req.getRequestDispatcher("/admin/shipments.jsp").forward(req, resp);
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
    String carrier = req.getParameter("carrier");
    String trackingCode = req.getParameter("trackingCode");
    String status = req.getParameter("status");
    String failReason = req.getParameter("failReason");
    String proofImage = null;
    try {
      Part filePart = req.getPart("proofImage");
      if (filePart != null && filePart.getSize() > 0) {
        proofImage = filePart.getSubmittedFileName();
        String uploadDir = getServletContext().getRealPath("/assets/shipments");
        File dir = new File(uploadDir);
        if (!dir.exists()) dir.mkdirs();
        try (InputStream in = filePart.getInputStream()) {
          Files.copy(in, new File(dir, proofImage).toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
      }
    } catch (Exception e) {}
    try (Connection con = Database.getConnection()) {
      String oldShipmentStatus = null;
      PreparedStatement ps0 = con.prepareStatement("SELECT status, proof_image FROM shipments WHERE order_id=?");
      ps0.setInt(1, orderId);
      ResultSet r0 = ps0.executeQuery();
      if (r0.next()) {
        oldShipmentStatus = r0.getString("status");
        if (proofImage == null) proofImage = r0.getString("proof_image");
      }
      r0.close(); ps0.close();
      PreparedStatement ps = con.prepareStatement(
        "INSERT INTO shipments (order_id, carrier, tracking_code, status, fail_reason, proof_image) VALUES (?,?,?,?,?,?) " +
        "ON DUPLICATE KEY UPDATE carrier=VALUES(carrier), tracking_code=VALUES(tracking_code), status=VALUES(status), fail_reason=VALUES(fail_reason), proof_image=VALUES(proof_image), updated_at=CURRENT_TIMESTAMP");
      ps.setInt(1, orderId);
      ps.setString(2, carrier);
      ps.setString(3, trackingCode);
      ps.setString(4, status);
      ps.setString(5, failReason);
      ps.setString(6, proofImage);
      ps.executeUpdate();
      ps.close();
      String oldStatus = null;
      int customerId = 0;
      PreparedStatement ps1 = con.prepareStatement("SELECT status, user_id FROM orders WHERE id=?");
      ps1.setInt(1, orderId);
      ResultSet r1 = ps1.executeQuery();
      if (r1.next()) { oldStatus = r1.getString("status"); customerId = r1.getInt("user_id"); }
      r1.close(); ps1.close();
      if ("Đang giao".equals(status) || "Đã giao".equals(status)) {
        PreparedStatement ps2 = con.prepareStatement("UPDATE orders SET status=? WHERE id=?");
        ps2.setString(1, status);
        ps2.setInt(2, orderId);
        ps2.executeUpdate();
        ps2.close();
        if (oldStatus != null && !oldStatus.equals(status)) {
          OrderHistory.log(con, orderId, oldStatus, status, adminName, "Giao hàng: " + carrier + " " + (trackingCode == null ? "" : trackingCode));
          if (customerId > 0) {
            String notiMsg = "Đã giao".equals(status)
              ? "Đơn hàng của bạn đã được giao thành công."
              : "Đơn hàng của bạn đang được giao. Đơn vị vận chuyển: " + carrier + ", mã vận đơn: " + trackingCode + ".";
            NotificationHelper.create(con, customerId, "Đơn hàng #" + orderId + " " + ("Đã giao".equals(status) ? "đã giao" : "đang giao"), notiMsg, "/order-detail?id=" + orderId);
          }
        }
      } else if ("Giao thất bại".equals(status) && !"Giao thất bại".equals(oldShipmentStatus) && customerId > 0) {
        String notiMsg = "Giao hàng thất bại." + (failReason != null && !failReason.isEmpty() ? " Lý do: " + failReason : "") + " Shop sẽ liên hệ lại với bạn.";
        NotificationHelper.create(con, customerId, "Đơn hàng #" + orderId + " giao thất bại", notiMsg, "/order-detail?id=" + orderId);
      }
    } catch (Exception e) {
      throw new ServletException(e);
    }
    resp.sendRedirect(req.getContextPath() + "/admin/shipments?done=1");
  }
}