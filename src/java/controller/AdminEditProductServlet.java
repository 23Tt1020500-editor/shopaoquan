package controller;

import data.dao.Database;
import java.io.IOException;
import java.sql.*;
import java.util.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.Category;
import model.Product;

@WebServlet("/admin/edit-product")
public class AdminEditProductServlet extends HttpServlet {
  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    int id = Integer.parseInt(req.getParameter("id"));//day
    Product p = null;
    List<Category> categories = new ArrayList<>();
    try (Connection con = Database.getConnection()) {
      PreparedStatement ps = con.prepareStatement("SELECT * FROM products WHERE id=?");
      ps.setInt(1, id);
      ResultSet rs = ps.executeQuery();
      if (rs.next()) {
        p = new Product();
        p.setId(rs.getInt("id"));
        p.setName(rs.getString("name"));
        p.setPrice(rs.getInt("price"));
        p.setImage(rs.getString("image"));
        p.setDescription(rs.getString("description"));
        p.setCategoryId(rs.getInt("category_id"));
        p.setStock(rs.getInt("stock"));
      }
      ResultSet rc = con.createStatement().executeQuery("SELECT * FROM categories ORDER BY id");
      while (rc.next()) {
        Category c = new Category();
        c.setId(rc.getInt("id"));
        c.setName(rc.getString("name"));
        categories.add(c);
      }
    } catch (Exception e) {
      throw new ServletException(e);
    }
    req.setAttribute("product", p);
    req.setAttribute("categories", categories);
    req.getRequestDispatcher("/admin/edit-product.jsp").forward(req, resp);
  }

  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    int id = Integer.parseInt(req.getParameter("id"));//day
    try (Connection con = Database.getConnection()) {
      PreparedStatement ps = con.prepareStatement(
        "UPDATE products SET name=?, price=?, image=?, description=?, category_id=?, stock=? WHERE id=?");
      ps.setString(1, req.getParameter("name"));//day
      ps.setInt(2, Integer.parseInt(req.getParameter("price")));//day
      ps.setString(3, req.getParameter("image"));//
      ps.setString(4, req.getParameter("description"));//
      ps.setInt(5, Integer.parseInt(req.getParameter("categoryId")));//
      ps.setInt(6, Integer.parseInt(req.getParameter("stock")));//
      ps.setInt(7, id);
      ps.executeUpdate();
    } catch (Exception e) {
      throw new ServletException(e);
    }
    resp.sendRedirect(req.getContextPath() + "/admin/products");
  }
}