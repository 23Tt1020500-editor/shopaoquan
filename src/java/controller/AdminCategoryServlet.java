package controller;

import data.dao.Database;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Category;

@WebServlet("/admin/categories")
public class AdminCategoryServlet extends HttpServlet {

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    HttpSession session = req.getSession(false);
    if (session == null || !"Admin".equals(session.getAttribute("userRole"))) {
      resp.sendRedirect(req.getContextPath() + "/login");
      return;
    }
    String action = req.getParameter("action");//day
    if ("delete".equals(action)) {
      String idStr = req.getParameter("id");//day
      if (idStr != null) {
        try (Connection c = Database.getConnection()) {
          int id = Integer.parseInt(idStr);
          int count = 0;
          try (PreparedStatement p = c.prepareStatement("SELECT COUNT(*) FROM products WHERE category_id=?")) {
            p.setInt(1, id);
            try (ResultSet r = p.executeQuery()) {
              if (r.next()) count = r.getInt(1);
            }
          }
          if (count > 0) {
            resp.sendRedirect(req.getContextPath() + "/admin/categories?err=hasproducts");
            return;
          }
          try (PreparedStatement p = c.prepareStatement("DELETE FROM categories WHERE id=?")) {
            p.setInt(1, id);
            p.executeUpdate();
          }
        } catch (Exception e) {
          throw new ServletException(e);
        }
      }
      resp.sendRedirect(req.getContextPath() + "/admin/categories?done=1");
      return;
    }
    try (Connection c = Database.getConnection();
         PreparedStatement p = c.prepareStatement("SELECT id, name FROM categories ORDER BY id");
         ResultSet r = p.executeQuery()) {
      List<Category> list = new ArrayList<>();
      while (r.next()) {
        Category cat = new Category();
        cat.setId(r.getInt("id"));
        cat.setName(r.getString("name"));
        list.add(cat);
      }
      req.setAttribute("categories", list);
    } catch (Exception e) {
      throw new ServletException(e);
    }
    req.getRequestDispatcher("/admin/categories.jsp").forward(req, resp);
  }

  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    req.setCharacterEncoding("UTF-8");
    HttpSession session = req.getSession(false);
    if (session == null || !"Admin".equals(session.getAttribute("userRole"))) {
      resp.sendRedirect(req.getContextPath() + "/login");
      return;
    }
    String name = req.getParameter("name");//day
    if (name != null && !name.trim().isEmpty()) {
      try (Connection c = Database.getConnection();
           PreparedStatement p = c.prepareStatement("INSERT INTO categories (name) VALUES (?)")) {
        p.setString(1, name.trim());
        p.executeUpdate();
      } catch (Exception e) {
        throw new ServletException(e);
      }
    }
    resp.sendRedirect(req.getContextPath() + "/admin/categories");
  }
}