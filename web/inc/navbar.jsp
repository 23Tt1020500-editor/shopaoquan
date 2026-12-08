<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<nav style="background:#2E4B3A;padding:12px 32px;display:flex;gap:20px;align-items:center;flex-wrap:wrap">
  <a href="${pageContext.request.contextPath}/home" style="color:#fff;text-decoration:none;font-weight:700">Trang chủ</a>
  <a href="javascript:void(0)" onclick="filterCategory(0)" style="color:#fff;text-decoration:none">Tất cả</a>
  <a href="${pageContext.request.contextPath}/chat-page" style="color:#fff;text-decoration:none;font-weight:700">Chat với shop</a>
  <c:forEach var="c" items="${categories}">
    <a href="javascript:void(0)" onclick="filterCategory(${c.id})" style="color:#fff;text-decoration:none">${c.name}</a>
  </c:forEach>
  <input id="search-input" type="text" placeholder="Tìm áo, quần..." onkeyup="searchProducts()" style="margin-left:auto;padding:8px 14px;border-radius:999px;border:0;outline:none">
</nav>