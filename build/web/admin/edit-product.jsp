<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<jsp:include page="/admin/admin-header.jsp"/>
<h1>Sửa sản phẩm</h1>
<form action="${pageContext.request.contextPath}/admin/edit-product" method="post" style="max-width:560px;background:#fff;padding:32px;border-radius:20px;box-shadow:0 8px 24px rgba(34,56,44,.08)">
  <input type="hidden" name="id" value="${product.id}">
  <div style="margin-bottom:18px">
    <label style="display:block;margin-bottom:8px;font-weight:600">Tên sản phẩm</label>
    <input name="name" value="${product.name}" required style="width:100%">
  </div>
  <div style="margin-bottom:18px">
    <label style="display:block;margin-bottom:8px;font-weight:600">Giá (đ)</label>
    <input type="number" name="price" value="${product.price}" required style="width:100%">
  </div>
  <div style="margin-bottom:18px">
    <label style="display:block;margin-bottom:8px;font-weight:600">Ảnh</label>
    <input name="image" value="${product.image}" style="width:100%">
  </div>
  <div style="margin-bottom:18px">
    <label style="display:block;margin-bottom:8px;font-weight:600">Mô tả</label>
    <textarea name="description" rows="4" style="width:100%">${product.description}</textarea>
  </div>
  <div style="margin-bottom:18px">
    <label style="display:block;margin-bottom:8px;font-weight:600">Danh mục</label>
    <select name="categoryId" style="width:100%">
      <c:forEach var="c" items="${categories}">
        <option value="${c.id}" ${c.id == product.categoryId ? 'selected' : ''}>${c.name}</option>
      </c:forEach>
    </select>
  </div>
  <div style="margin-bottom:24px">
    <label style="display:block;margin-bottom:8px;font-weight:600">Tồn kho</label>
    <input type="number" name="stock" value="${product.stock}" style="width:100%">
  </div>
  <button class="btn-dark" type="submit" style="width:100%;padding:14px;font-size:16px">Lưu thay đổi</button>
</form>
<jsp:include page="/admin/admin-footer.jsp"/>