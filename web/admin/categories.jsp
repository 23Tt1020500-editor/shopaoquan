<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<jsp:include page="/admin/admin-header.jsp"/>
<div style="padding:24px">
  <h1 style="margin:0 0 16px">Quản lý danh mục</h1>
  <c:if test="${param.done == '1'}">
    <p style="background:#EAF0EB;border:1px solid #2E4B3A;color:#2E4B3A;border-radius:8px;padding:10px 16px">Đã xóa danh mục.</p>
  </c:if>
  <c:if test="${param.err == 'hasproducts'}">
    <p style="background:#FDECEA;border:1px solid #C62828;color:#C62828;border-radius:8px;padding:10px 16px">Danh mục còn sản phẩm, không xóa được. Hãy chuyển hoặc xóa hết sản phẩm trong danh mục đó trước.</p>
  </c:if>
  <form action="${pageContext.request.contextPath}/admin/categories" method="post" style="background:#fff;border-radius:12px;padding:16px;margin-bottom:20px;box-shadow:0 2px 8px rgba(0,0,0,.06);display:flex;gap:10px;align-items:center;flex-wrap:wrap">
    <input type="text" name="name" placeholder="Tên danh mục mới" required style="flex:1;min-width:200px;padding:10px;border:1px solid #DCE8DE;border-radius:8px">
    <button type="submit" style="background:#2E4B3A;color:#fff;border:0;padding:10px 20px;border-radius:999px;cursor:pointer;font-weight:700">+ Thêm danh mục</button>
  </form>
  <div style="background:#fff;border-radius:12px;overflow:hidden;box-shadow:0 2px 8px rgba(0,0,0,.06)">
    <table style="width:100%;border-collapse:collapse">
      <thead>
        <tr style="background:#2E4B3A;color:#fff;text-align:left">
          <th style="padding:12px 16px;width:80px">ID</th>
          <th style="padding:12px 16px">Tên danh mục</th>
          <th style="padding:12px 16px;width:120px">Thao tác</th>
        </tr>
      </thead>
      <tbody>
        <c:forEach var="c" items="${categories}">
          <tr style="border-top:1px solid #E5E7EB">
            <td style="padding:12px 16px">${c.id}</td>
            <td style="padding:12px 16px">${c.name}</td>
            <td style="padding:12px 16px">
              <a href="${pageContext.request.contextPath}/admin/categories?action=delete&id=${c.id}" style="color:#C62828;text-decoration:none;font-weight:600">Xóa</a>
            </td>
          </tr>
        </c:forEach>
      </tbody>
    </table>
  </div>
  <p style="color:#666;font-size:13px;margin-top:12px">Lưu ý: chỉ xóa được danh mục không còn sản phẩm. Danh mục trùng tên mà không có sản phẩm thì xóa thoải mái.</p>
</div>
<jsp:include page="/admin/admin-footer.jsp"/>