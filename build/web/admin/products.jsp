<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<fmt:setLocale value="vi_VN"/>
<jsp:include page="/admin/admin-header.jsp"/>
<h1>Sản phẩm</h1>
<p style="text-align:right;margin-bottom:20px"><a href="${pageContext.request.contextPath}/insert" class="btn-dark" style="display:inline-block;text-decoration:none">+ Thêm sản phẩm</a></p>
<table class="admin-table">
  <tr><th>ID</th><th>Tên</th><th>Giá</th><th>Danh mục</th><th>Tồn kho</th><th></th></tr>
  <c:forEach var="p" items="${products}">
    <tr>
      <td>${p.id}</td>
      <td>${p.name}</td>
      <td><fmt:formatNumber value="${p.price}" pattern="#,##0"/>đ</td>
      <td>${p.categoryId}</td>
      <td>${p.stock}</td>
      <td>
        <a href="${pageContext.request.contextPath}/admin/edit-product?id=${p.id}">Sửa</a>
        | <a href="${pageContext.request.contextPath}/admin/delete-product?id=${p.id}" onclick="return confirm('Bạn chắc chắn muốn xóa sản phẩm này?')">Xóa</a>
      </td>
    </tr>
  </c:forEach>
</table>
<jsp:include page="/admin/admin-footer.jsp"/>