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

@WebServlet("/home")
public class HomeServlet extends HttpServlet {
  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    String category = req.getParameter("category");//day
    int categoryId = 0;
    try { categoryId = Integer.parseInt(category); } catch (Exception e) { categoryId = 0; }

    List<Category> categories = new ArrayList<>();
    List<Product> products = new ArrayList<>();
    try (Connection con = Database.getConnection()) {
      Statement st = con.createStatement();
      ResultSet rc = st.executeQuery("SELECT * FROM categories ORDER BY id");
      while (rc.next()) categories.add(new Category(rc.getInt("id"), rc.getString("name")));

      ResultSet rp;
      if (categoryId > 0) {
        PreparedStatement ps = con.prepareStatement(
            "SELECT * FROM products WHERE category_id = ? ORDER BY id DESC");
        ps.setInt(1, categoryId);
        rp = ps.executeQuery();
      } else {
        rp = st.executeQuery("SELECT * FROM products ORDER BY id DESC");
      }
      while (rp.next()) {
        Product p = new Product();
        p.setId(rp.getInt("id"));
        p.setName(rp.getString("name"));
        p.setPrice(rp.getInt("price"));
        p.setImage(rp.getString("image"));
        p.setDescription(rp.getString("description"));
        p.setCategoryId(rp.getInt("category_id"));
        p.setStock(rp.getInt("stock"));
        products.add(p);
      }
    } catch (Exception e) {
      throw new ServletException(e);
    }
    req.setAttribute("categories", categories);
    req.setAttribute("products", products);
    req.getRequestDispatcher("/views/home.jsp").forward(req, resp);
  }
}