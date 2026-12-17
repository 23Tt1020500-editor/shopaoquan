package controller;

import data.dao.Database;
import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.sql.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/return-order")
@MultipartConfig(maxFileSize = 52428800)
public class ReturnOrderServlet extends HttpServlet {

  private String savePart(Part part, HttpServletRequest req) throws IOException {
    String submitted = Paths.get(part.getSubmittedFileName()).getFileName().toString();
    String dir = getServletContext().getRealPath("/assets/returns");
    new File(dir).mkdirs();
    String fileName = System.currentTimeMillis() + "_" + submitted;
    part.write(dir + File.separator + fileName);
    return fileName;
  }

  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    req.setCharacterEncoding("UTF-8");
    HttpSession session = req.getSession(false);
    if (session == null || session.getAttribute("userId") == null) {
      resp.sendRedirect(req.getContextPath() + "/login");
      return;
    }
    int userId = (Integer) session.getAttribute("userId");
    String id = req.getParameter("id");//day
    String reason = req.getParameter("returnReason");//day
    String bank = req.getParameter("returnBank");//day
    String account = req.getParameter("returnAccount");//day
    String image = null;
    String video = null;
    try {
      Part imagePart = req.getPart("returnImage");
      if (imagePart != null && imagePart.getSize() > 0) image = savePart(imagePart, req);
      Part videoPart = req.getPart("returnVideo");
      if (videoPart != null && videoPart.getSize() > 0) video = savePart(videoPart, req);
    } catch (Exception e) {
    }
    try (Connection con = Database.getConnection();
         PreparedStatement ps = con.prepareStatement(
           "UPDATE orders SET status='Yêu cầu hoàn hàng', return_reason=?, return_image=?, return_video=?, return_bank=?, return_account=? WHERE id=? AND user_id=? AND status='Đã giao'")) {
      ps.setString(1, reason);
      ps.setString(2, image);
      ps.setString(3, video);
      ps.setString(4, bank);
      ps.setString(5, account);
      ps.setInt(6, Integer.parseInt(id));
      ps.setInt(7, userId);
      ps.executeUpdate();
    } catch (Exception e) {
      throw new ServletException(e);
    }
    resp.sendRedirect(req.getContextPath() + "/my-orders");
  }
}