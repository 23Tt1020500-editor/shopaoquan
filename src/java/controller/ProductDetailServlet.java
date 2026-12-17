package controller;

import data.dao.Database;
import java.io.IOException;
import java.sql.*;
import java.util.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.Product;
import model.Review;

@WebServlet("/product-detail")
public class ProductDetailServlet extends HttpServlet {
  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    HttpSession session = req.getSession(false);
    Integer userId = session != null ? (Integer) session.getAttribute("userId") : null;
    int id = 0;
    try { id = Integer.parseInt(req.getParameter("id")); } catch (Exception ignored) {}//day
    Product product = null;
    List<Review> reviews = new ArrayList<>();
    boolean canReview = false;
    Review myReview = null;
    try (Connection con = Database.getConnection()) {
      PreparedStatement ps = con.prepareStatement("SELECT * FROM products WHERE id=?");
      ps.setInt(1, id);
      ResultSet rs = ps.executeQuery();
      if (rs.next()) {
        product = new Product();
        product.setId(rs.getInt("id"));
        product.setName(rs.getString("name"));
        product.setPrice(rs.getInt("price"));
        product.setImage(rs.getString("image"));
        product.setDescription(rs.getString("description"));
        product.setCategoryId(rs.getInt("category_id"));
        product.setStock(rs.getInt("stock"));
        product.setStockS(rs.getInt("stock_s"));
        product.setStockM(rs.getInt("stock_m"));
        product.setStockL(rs.getInt("stock_l"));
        product.setStockXl(rs.getInt("stock_xl"));
        product.setStockXxl(rs.getInt("stock_xxl"));
      }
      PreparedStatement pr = con.prepareStatement(
        "SELECT r.rating, r.comment, r.image, r.video, u.name AS user_name FROM reviews r LEFT JOIN users u ON u.id = r.user_id WHERE r.product_id=? ORDER BY r.id DESC");
      pr.setInt(1, id);
      ResultSet rr = pr.executeQuery();
      while (rr.next()) {
        Review r = new Review();
        r.setRating(rr.getInt("rating"));
        r.setComment(rr.getString("comment"));
        r.setImage(rr.getString("image"));
        r.setVideo(rr.getString("video"));
        r.setUserName(rr.getString("user_name"));
        reviews.add(r);
      }
      if (userId != null) {
        PreparedStatement pc = con.prepareStatement(
          "SELECT COUNT(*) FROM orders o JOIN order_details d ON o.id=d.order_id " +
          "WHERE o.user_id=? AND o.status='Đã giao' AND d.product_id=?");
        pc.setInt(1, userId);
        pc.setInt(2, id);
        ResultSet rc = pc.executeQuery();
        if (rc.next() && rc.getInt(1) > 0) canReview = true;
        PreparedStatement pm = con.prepareStatement(
          "SELECT id, rating, comment, image, video FROM reviews WHERE product_id=? AND user_id=?");
        pm.setInt(1, id);
        pm.setInt(2, userId);
        ResultSet rm = pm.executeQuery();
        if (rm.next()) {
          myReview = new Review();
          myReview.setId(rm.getInt("id"));
          myReview.setRating(rm.getInt("rating"));
          myReview.setComment(rm.getString("comment"));
          myReview.setImage(rm.getString("image"));
          myReview.setVideo(rm.getString("video"));
        }
      }
    } catch (Exception e) {
      throw new ServletException(e);
    }
    if (product == null) {
      resp.sendRedirect(req.getContextPath() + "/home");
      return;
    }
    req.setAttribute("product", product);
    req.setAttribute("reviews", reviews);
    req.setAttribute("canReview", canReview);
    req.setAttribute("myReview", myReview);
    req.getRequestDispatcher("/views/product-detail.jsp").forward(req, resp);
  }
}