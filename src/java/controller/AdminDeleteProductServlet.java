package controller;

import data.dao.Database;
import java.io.IOException;
import java.sql.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/admin/delete-product")
public class AdminDeleteProductServlet extends HttpServlet {
  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    HttpSession session = req.getSession(false);
    if (session == null || !"Admin".equals(session.getAttribute("userRole"))) {
      resp.sendRedirect(req.getContextPath() + "/login");
      return;
    }
    int id = 0;
    try { id = Integer.parseInt(req.getParameter("id")); } catch (Exception ignored) {}//day
    try (Connection con = Database.getConnection()) {
      PreparedStatement pr = con.prepareStatement("DELETE FROM reviews WHERE product_id=?");
      pr.setInt(1, id);
      pr.executeUpdate();
      PreparedStatement ps = con.prepareStatement("DELETE FROM products WHERE id=?");
      ps.setInt(1, id);
      ps.executeUpdate();
    } catch (Exception e) {
      throw new ServletException(e);
    }
    resp.sendRedirect(req.getContextPath() + "/admin/products");
  }
}