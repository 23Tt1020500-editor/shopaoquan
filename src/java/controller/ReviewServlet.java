package controller;

import data.dao.Database;
import java.io.File;
import java.io.IOException;
import java.sql.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/review")
@MultipartConfig(maxFileSize = 52428800)
public class ReviewServlet extends HttpServlet {
  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    req.setCharacterEncoding("UTF-8");
    HttpSession session = req.getSession(false);
    Integer userId = session != null ? (Integer) session.getAttribute("userId") : null;
    int productId = 0;
    int rating = 5;
    try { productId = Integer.parseInt(req.getParameter("productId")); } catch (Exception ignored) {}//
    try { rating = Integer.parseInt(req.getParameter("rating")); } catch (Exception ignored) {}//
    String comment = req.getParameter("comment");//
    if (userId == null) {
      resp.sendRedirect(req.getContextPath() + "/views/login.jsp");
      return;
    }
    String image = saveFile(req, "reviewImage");
    String video = saveFile(req, "reviewVideo");
    try (Connection con = Database.getConnection()) {
      PreparedStatement chk = con.prepareStatement(
        "SELECT id, image, video FROM reviews WHERE product_id=? AND user_id=?");
      chk.setInt(1, productId);
      chk.setInt(2, userId);
      ResultSet cr = chk.executeQuery();
      if (cr.next()) {
        int existingId = cr.getInt("id");
        if (image == null) image = cr.getString("image");
        if (video == null) video = cr.getString("video");
        PreparedStatement ps = con.prepareStatement(
          "UPDATE reviews SET rating=?, comment=?, image=?, video=? WHERE id=? AND user_id=?");
        ps.setInt(1, rating);
        ps.setString(2, comment);
        ps.setString(3, image);
        ps.setString(4, video);
        ps.setInt(5, existingId);
        ps.setInt(6, userId);
        ps.executeUpdate();
      } else {
        PreparedStatement ps = con.prepareStatement(
          "INSERT INTO reviews(product_id, user_id, rating, comment, image, video) VALUES(?, ?, ?, ?, ?, ?)");
        ps.setInt(1, productId);
        ps.setInt(2, userId);
        ps.setInt(3, rating);
        ps.setString(4, comment);
        ps.setString(5, image);
        ps.setString(6, video);
        ps.executeUpdate();
      }
      resp.sendRedirect(req.getContextPath() + "/product-detail?id=" + productId);
    } catch (Exception e) {
      throw new ServletException(e);
    }
  }

  private String saveFile(HttpServletRequest req, String partName) {
    try {
      Part part = req.getPart(partName);
      if (part == null || part.getSize() <= 0) return null;
      String submitted = part.getSubmittedFileName();
      if (submitted == null || submitted.isEmpty()) return null;
      String fileNameOnly = new File(submitted).getName();
      String uploadDir = getServletContext().getRealPath("/assets/reviews");
      File dir = new File(uploadDir);
      if (!dir.exists()) dir.mkdirs();
      part.write(uploadDir + File.separator + fileNameOnly);
      return fileNameOnly;
    } catch (Exception e) {
      return null;
    }
  }
}