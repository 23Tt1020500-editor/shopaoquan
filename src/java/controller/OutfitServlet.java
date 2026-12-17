package controller;

import data.dao.Database;
import java.io.IOException;
import java.sql.*;
import java.util.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.Product;

@WebServlet("/outfit")
public class OutfitServlet extends HttpServlet {

  private boolean isDress(Product p) {
    String n = p.getName() == null ? "" : p.getName().toLowerCase();
    if (n.contains("chân váy")) return false;
    return n.contains("đầm") || n.contains("váy") || n.contains("dress");
  }

  private List<Product> loadProducts(Connection con, boolean isTop, String style) throws Exception {
    String sql = isTop
      ? "SELECT * FROM products WHERE category_id != 3 AND stock > 0"
      : "SELECT * FROM products WHERE category_id = 3 AND stock > 0";
    if (style != null && !style.isEmpty()) {
      sql += " AND style=?";
    }
    PreparedStatement ps = con.prepareStatement(sql);
    if (style != null && !style.isEmpty()) ps.setString(1, style);
    ResultSet rs = ps.executeQuery();
    List<Product> list = new ArrayList<>();
    while (rs.next()) {
      Product p = new Product();
      p.setId(rs.getInt("id"));
      p.setName(rs.getString("name"));
      p.setPrice(rs.getInt("price"));
      p.setImage(rs.getString("image"));
      p.setDescription(rs.getString("description"));
      p.setCategoryId(rs.getInt("category_id"));
      p.setStock(rs.getInt("stock"));
      list.add(p);
    }
    rs.close(); ps.close();
    return list;
  }

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    String occasion = req.getParameter("occasion");//day
    String budgetParam = req.getParameter("budget");//
    String size = req.getParameter("size");//
    if (size == null || size.isEmpty()) size = "M";
    int budgetMax = 0;
    try { if (budgetParam != null) budgetMax = Integer.parseInt(budgetParam); } catch (Exception e) {}
    if (occasion != null && !occasion.isEmpty()) {
      try (Connection con = Database.getConnection()) {
        List<Product> tops = loadProducts(con, true, occasion);
        if (tops.isEmpty()) tops = loadProducts(con, true, null);
        List<Product> bottoms = loadProducts(con, false, occasion);
        if (bottoms.isEmpty()) {
          bottoms = loadProducts(con, false, null);
          if ("Đi làm".equals(occasion) || "Dự tiệc".equals(occasion)) {
            List<Product> formal = new ArrayList<>();
            for (Product b : bottoms) {
              String n = b.getName() == null ? "" : b.getName().toLowerCase();
              if (!n.contains("short") && !n.contains("jean")) formal.add(b);
            }
            if (!formal.isEmpty()) bottoms = formal;
          }
        }
        if (!tops.isEmpty()) {
          Collections.shuffle(tops);
          Collections.shuffle(bottoms);
          Product top = null;
          Product bottom = null;
          boolean overBudget = false;
          if (budgetMax > 0) {
            outer:
            for (Product t : tops) {
              if (isDress(t)) {
                if (t.getPrice() <= budgetMax) { top = t; bottom = null; break outer; }
              } else {
                for (Product b : bottoms) {
                  if (t.getPrice() + b.getPrice() <= budgetMax) { top = t; bottom = b; break outer; }
                }
              }
            }
            if (top == null) {
              Product cheapestDress = null;
              for (Product t : tops) {
                if (isDress(t) && (cheapestDress == null || t.getPrice() < cheapestDress.getPrice())) cheapestDress = t;
              }
              Product cheapestTop = null;
              Product cheapestBottom = null;
              if (!bottoms.isEmpty()) {
                Product ct = tops.get(0);
                Product cb = bottoms.get(0);
                for (Product t : tops) if (t.getPrice() < ct.getPrice()) ct = t;
                for (Product b : bottoms) if (b.getPrice() < cb.getPrice()) cb = b;
                cheapestTop = ct;
                cheapestBottom = cb;
              }
              if (cheapestDress != null && (cheapestTop == null || cheapestDress.getPrice() <= cheapestTop.getPrice() + cheapestBottom.getPrice())) {
                top = cheapestDress; bottom = null;
              } else if (cheapestTop != null) {
                top = cheapestTop; bottom = cheapestBottom;
              }
              if (top != null) overBudget = true;
            }
          } else {
            top = tops.get(0);
            if (isDress(top)) {
              bottom = null;
            } else if (!bottoms.isEmpty()) {
              bottom = bottoms.get(0);
            } else {
              top = null;
              for (Product t : tops) {
                if (isDress(t)) { top = t; break; }
              }
              bottom = null;
            }
          }
          if (top != null) {
            req.setAttribute("top", top);
            req.setAttribute("bottom", bottom);
            req.setAttribute("total", top.getPrice() + (bottom == null ? 0 : bottom.getPrice()));
            req.setAttribute("overBudget", overBudget);
          } else {
            req.setAttribute("noOutfit", true);
          }
        } else {
          req.setAttribute("noOutfit", true);
        }
      } catch (Exception e) {
        throw new ServletException(e);
      }
    }
    req.setAttribute("occasion", occasion == null ? "" : occasion);
    req.setAttribute("budget", budgetParam == null ? "0" : budgetParam);
    req.setAttribute("size", size);
    req.getRequestDispatcher("/views/outfit.jsp").forward(req, resp);
  }
}