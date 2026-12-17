package controller;

import data.dao.Database;
import java.io.IOException;
import java.sql.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {
  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    HttpSession session = req.getSession(false);
    if (session != null) session.invalidate();//day
    Cookie c = new Cookie("remember", "");
    c.setMaxAge(0);
    c.setPath(req.getContextPath());
    resp.addCookie(c);
    resp.sendRedirect(req.getContextPath() + "/home");
  }
}