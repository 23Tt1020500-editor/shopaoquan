package controller;

import data.dao.Database;
import java.io.IOException;
import java.sql.*;
import java.util.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.Product;

@WebServlet("/admin/products")
public class AdminProductServlet extends HttpServlet {
  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    List<Product> products = new ArrayList<>();
    try (Connection con = Database.getConnection()) {
      ResultSet rs = con.createStatement().executeQuery("SELECT * FROM products ORDER BY id DESC");
      while (rs.next()) {
        Product p = new Product();
        p.setId(rs.getInt("id"));
        p.setName(rs.getString("name"));
        p.setPrice(rs.getInt("price"));
        p.setImage(rs.getString("image"));
        p.setCategoryId(rs.getInt("category_id"));
        p.setStock(rs.getInt("stock"));
        products.add(p);
      }
    } catch (Exception e) {
      throw new ServletException(e);
    }
    req.setAttribute("products", products);
    req.getRequestDispatcher("/admin/products.jsp").forward(req, resp);
  }

  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    String id = req.getParameter("id");//day
    if (id != null) {
      try (Connection con = Database.getConnection()) {
        PreparedStatement ps = con.prepareStatement("DELETE FROM products WHERE id=?");
        ps.setInt(1, Integer.parseInt(id));
        ps.executeUpdate();
      } catch (Exception e) {
        throw new ServletException(e);
      }
    }
    resp.sendRedirect(req.getContextPath() + "/admin/products");
  }
}