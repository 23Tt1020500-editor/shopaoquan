package controller;

import data.dao.Database;
import java.io.IOException;
import java.sql.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/review")
public class ReviewServlet extends HttpServlet {
  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    HttpSession session = req.getSession(false);
    Integer userId = session != null ? (Integer) session.getAttribute("userId") : null;
    int productId = 0;
    int rating = 5;
    try { productId = Integer.parseInt(req.getParameter("productId")); } catch (Exception ignored) {}
    try { rating = Integer.parseInt(req.getParameter("rating")); } catch (Exception ignored) {}
    String comment = req.getParameter("comment");
    if (userId == null) {
      resp.sendRedirect(req.getContextPath() + "/views/login.jsp");
      return;
    }
    try (Connection con = Database.getConnection()) {
      PreparedStatement ps = con.prepareStatement(
        "INSERT INTO reviews(product_id, user_id, rating, comment) VALUES(?, ?, ?, ?)");
      ps.setInt(1, productId);
      ps.setInt(2, userId);
      ps.setInt(3, rating);
      ps.setString(4, comment);
      ps.executeUpdate();
      resp.sendRedirect(req.getContextPath() + "/product-detail?id=" + productId);
    } catch (Exception e) {
      throw new ServletException(e);
    }
  }
}