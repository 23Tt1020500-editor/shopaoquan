package controller;

import data.dao.Database;
import java.io.IOException;
import java.sql.*;
import java.util.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {
  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    HttpSession session = req.getSession(false);
    Integer userId = session != null ? (Integer) session.getAttribute("userId") : null;
    List<String> addresses = new ArrayList<>();
    if (userId != null) {
      try (Connection con = Database.getConnection()) {
        PreparedStatement ps = con.prepareStatement(
          "SELECT name, phone, address FROM addresses WHERE user_id=? ORDER BY id DESC");
        ps.setInt(1, userId);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) addresses.add(rs.getString("name") + " | " + rs.getString("phone") + " | " + rs.getString("address"));
      } catch (Exception e) {
        throw new ServletException(e);
      }
    }
    List<String> myVouchers = new ArrayList<>();
    if (userId != null) {
      try (Connection con = Database.getConnection()) {
        PreparedStatement pv = con.prepareStatement(
          "SELECT voucher_code FROM user_vouchers WHERE user_id=? AND used=0");
        pv.setInt(1, userId);
        ResultSet rv = pv.executeQuery();
        while (rv.next()) myVouchers.add(rv.getString("voucher_code"));
      } catch (Exception e) {
        throw new ServletException(e);
      }
    }
    req.setAttribute("addresses", addresses);
    req.setAttribute("myVouchers", myVouchers);
    req.getRequestDispatcher("/views/checkout.jsp").forward(req, resp);
  }

  private static int parseInt(String s, int def) {
    try { return Integer.parseInt(s); } catch (Exception e) { return def; }
  }

  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    HttpSession session = req.getSession(false);
    Integer userId = session != null ? (Integer) session.getAttribute("userId") : null;
    String name = req.getParameter("name");//ten
    if (name == null || name.trim().isEmpty()) name = req.getParameter("fullname");
    String phone = req.getParameter("phone");//so
    String address = req.getParameter("address");//dc
    String payment = req.getParameter("payment");//thanhtoan
    String saveAddress = req.getParameter("saveAddress");//tichchonluudc

    int subtotal = parseInt(req.getParameter("subtotal"), 0);
    String voucherCode = req.getParameter("voucherCode");//voucher
    int discount = 0;
    int ship = (subtotal >= 500000 || subtotal == 0) ? 0 : 30000;
    if (voucherCode != null && !voucherCode.trim().isEmpty()) {
      try (Connection con = Database.getConnection()) {
        PreparedStatement pv = con.prepareStatement("SELECT * FROM vouchers WHERE code=?");
        pv.setString(1, voucherCode.trim().toUpperCase());
        ResultSet rv = pv.executeQuery();
        if (rv.next() && subtotal >= rv.getInt("min_order")) {
          if (rv.getInt("free_ship") == 1) ship = 0;
          if (rv.getInt("discount_percent") > 0) discount = subtotal * rv.getInt("discount_percent") / 100;
          else discount = rv.getInt("discount_amount");
          if (discount > subtotal) discount = subtotal;
        }
      } catch (Exception e) {
        throw new ServletException(e);
      }
    }
    int total = subtotal - discount + ship;

    try (Connection con = Database.getConnection()) {
      if (saveAddress != null && userId != null) {
        PreparedStatement pa = con.prepareStatement(
          "INSERT INTO addresses(user_id, name, phone, address) VALUES(?, ?, ?, ?)");
        pa.setInt(1, userId);
        pa.setString(2, name);
        pa.setString(3, phone);
        pa.setString(4, address);
        pa.executeUpdate();
      }
      PreparedStatement ps = con.prepareStatement(
        "INSERT INTO orders(user_id, name, phone, address, payment_method, status, subtotal, total) VALUES(?, ?, ?, ?, ?, 'Chờ xác nhận', ?, ?)",
        Statement.RETURN_GENERATED_KEYS);
      if (userId == null) ps.setNull(1, Types.INTEGER);
      else ps.setInt(1, userId);
      ps.setString(2, name);
      ps.setString(3, phone);
      ps.setString(4, address);
      ps.setString(5, payment);
      ps.setInt(6, subtotal);
      ps.setInt(7, total);
      ps.executeUpdate();

      int orderId = 0;
      ResultSet keys = ps.getGeneratedKeys();
      if (keys.next()) orderId = keys.getInt(1);

      String[] ids = req.getParameterValues("productId");
      String[] names = req.getParameterValues("productName");
      String[] prices = req.getParameterValues("price");
      String[] qtys = req.getParameterValues("qty");
      String[] sizes = req.getParameterValues("size");
      if (orderId > 0 && ids != null && names != null && prices != null && qtys != null) {
        PreparedStatement ps2 = con.prepareStatement(
          "INSERT INTO order_details(order_id, product_id, product_name, size, price, qty) VALUES(?, ?, ?, ?, ?, ?)");
        for (int i = 0; i < ids.length; i++) {
          ps2.setInt(1, orderId);
          ps2.setInt(2, parseInt(ids[i], 0));
          ps2.setString(3, names[i]);
          ps2.setString(4, sizes != null && i < sizes.length ? sizes[i] : "");
          ps2.setInt(5, parseInt(prices[i], 0));
          ps2.setInt(6, parseInt(qtys[i], 1));
          ps2.executeUpdate();
        }
        ps2.close();
      }
      if (ids != null) {
        for (int i = 0; i < ids.length; i++) {
          String size = sizes != null && i < sizes.length ? sizes[i] : "";
          String col = "stock";
          if ("S".equals(size)) col = "stock_s";
          else if ("M".equals(size)) col = "stock_m";
          else if ("L".equals(size)) col = "stock_l";
          else if ("XL".equals(size)) col = "stock_xl";
          else if ("XXL".equals(size)) col = "stock_xxl";
          PreparedStatement pu = con.prepareStatement(
            "UPDATE products SET stock = stock - ?, " + col + " = " + col + " - ? WHERE id=?");
          pu.setInt(1, parseInt(qtys[i], 1));
          pu.setInt(2, parseInt(qtys[i], 1));
          pu.setInt(3, parseInt(ids[i], 0));
          pu.executeUpdate();
        }
      }
      if (voucherCode != null && !voucherCode.trim().isEmpty() && userId != null) {
        PreparedStatement pu2 = con.prepareStatement(
          "UPDATE user_vouchers SET used=1 WHERE user_id=? AND voucher_code=?");
        pu2.setInt(1, userId);
        pu2.setString(2, voucherCode.trim().toUpperCase());
        pu2.executeUpdate();
      }
      resp.sendRedirect(req.getContextPath() + "/my-orders?ordered=1");
    } catch (Exception e) {
      throw new ServletException(e);
    }
  }
}