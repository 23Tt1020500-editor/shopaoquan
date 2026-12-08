<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%
  int unreadChat = 0;
  try {
    java.sql.Connection c = data.dao.Database.getConnection();
    java.sql.PreparedStatement p = c.prepareStatement("SELECT COUNT(*) FROM chat_messages WHERE sender='Khach' AND is_read=0");
    java.sql.ResultSet r = p.executeQuery();
    if (r.next()) unreadChat = r.getInt(1);
    r.close(); p.close(); c.close();
  } catch (Exception e) {}
%>
<!DOCTYPE html>
<html lang="vi"><head>
  <meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Admin - Shop Áo Quần</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin.css">
</head><body><div>
<aside class="a-sidebar" style="position:fixed;left:0;top:0;bottom:0;width:240px;background:#0B1120;padding:20px 14px;overflow:auto;z-index:10">
  <div style="color:#fff;font-size:20px;font-weight:800;line-height:1.2;margin-bottom:20px">SHOP ÁO QUẦN<small style="display:block;font-size:12px;font-weight:400;color:#94A3B8;margin-top:4px">Quản trị hệ thống</small></div>
  <nav>
    <a href="${pageContext.request.contextPath}/admin/dashboard" style="display:block;color:#CBD5E1;text-decoration:none;padding:10px 12px;border-radius:8px">Tổng quan</a>
    <a href="${pageContext.request.contextPath}/admin/products" style="display:block;color:#CBD5E1;text-decoration:none;padding:10px 12px;border-radius:8px">Sản phẩm</a>
    <a href="${pageContext.request.contextPath}/admin/categories" style="display:block;color:#CBD5E1;text-decoration:none;padding:10px 12px;border-radius:8px">Danh mục</a>
    <a href="${pageContext.request.contextPath}/admin/orders" style="display:block;color:#CBD5E1;text-decoration:none;padding:10px 12px;border-radius:8px">Đơn hàng</a>
    <a href="${pageContext.request.contextPath}/admin/shipments" style="display:block;color:#CBD5E1;text-decoration:none;padding:10px 12px;border-radius:8px">Giao hàng</a>
    <a href="${pageContext.request.contextPath}/admin/returns" style="display:block;color:#CBD5E1;text-decoration:none;padding:10px 12px;border-radius:8px">Đổi trả/hoàn tiền</a>
    <a href="${pageContext.request.contextPath}/admin/users" style="display:block;color:#CBD5E1;text-decoration:none;padding:10px 12px;border-radius:8px">Người dùng</a>
    <a href="${pageContext.request.contextPath}/admin/chat" style="display:block;color:#CBD5E1;text-decoration:none;padding:10px 12px;border-radius:8px">Chat với khách<% if (unreadChat > 0) { %><span style="background:#E5484D;color:#fff;border-radius:999px;padding:1px 7px;font-size:12px;margin-left:4px"><%= unreadChat %></span><% } %></a>
    <a href="${pageContext.request.contextPath}/home" style="display:block;color:#CBD5E1;text-decoration:none;padding:10px 12px;border-radius:8px">Xem trang bán hàng</a>
  </nav>
  <div style="margin-top:20px;color:#94A3B8;font-size:13px">
    Đăng nhập với tư cách<br><b style="color:#fff">${sessionScope.userName}</b><br>
    <a href="${pageContext.request.contextPath}/logout" style="display:inline-block;margin-top:8px;color:#fff;background:#E5484D;text-decoration:none;padding:6px 12px;border-radius:8px">Đăng xuất</a>
  </div>
</aside>
<section class="a-main" style="margin-left:240px;padding:20px;display:block">