package controller;

import data.dao.Database;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.sql.*;
import java.util.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.Category;

@WebServlet("/insert")
@MultipartConfig
public class InsertProductServlet extends HttpServlet {
  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    List<Category> categories = new ArrayList<>();
    try (Connection con = Database.getConnection()) {
      ResultSet rs = con.createStatement().executeQuery("SELECT * FROM categories ORDER BY id");
      while (rs.next()) {
        Category c = new Category();
        c.setId(rs.getInt("id"));
        c.setName(rs.getString("name"));
        categories.add(c);
      }
    } catch (Exception e) {
      throw new ServletException(e);
    }
    req.setAttribute("categories", categories);
    req.getRequestDispatcher("/views/insert.jsp").forward(req, resp);
  }

  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    req.setCharacterEncoding("UTF-8");
    String name = req.getParameter("name");//day
    int price = 0;
    try { price = Integer.parseInt(req.getParameter("price")); } catch (Exception e) {}//day
    String description = req.getParameter("description");//day
    int categoryId = 1;
    try { categoryId = Integer.parseInt(req.getParameter("categoryId")); } catch (Exception e) {}//day
    int stock = 10;
    try { stock = Integer.parseInt(req.getParameter("stock")); } catch (Exception e) {}//day
    String image = req.getParameter("image");//day
    if (image == null) image = "";
    try {
      Part part = req.getPart("imageFile");
      if (part != null && part.getSize() > 0) {
        String fileName = Paths.get(part.getSubmittedFileName()).getFileName().toString();
        String uploadPath = getServletContext().getRealPath("/assets/images");
        Files.createDirectories(Paths.get(uploadPath));
        try (InputStream in = part.getInputStream()) {
          Files.copy(in, Paths.get(uploadPath, fileName), StandardCopyOption.REPLACE_EXISTING);
        }
        image = fileName;
      }
    } catch (Exception e) {}
    try (Connection con = Database.getConnection()) {
      PreparedStatement ps = con.prepareStatement(
        "INSERT INTO products(name, price, image, description, category_id, stock, stock_s, stock_m, stock_l, stock_xl, stock_xxl) VALUES(?, ?, ?, ?, ?, ?, 10, 10, 10, 10, 10)");
      ps.setString(1, name);
      ps.setInt(2, price);
      ps.setString(3, image);
      ps.setString(4, description);
      ps.setInt(5, categoryId);
      ps.setInt(6, stock);
      ps.executeUpdate();
    } catch (Exception e) {
      throw new ServletException(e);
    }
    resp.sendRedirect(req.getContextPath() + "/admin/products");
  }
}