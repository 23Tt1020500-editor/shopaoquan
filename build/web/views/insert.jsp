<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<jsp:include page="/inc/header.jsp"/>
<jsp:include page="/inc/navbar.jsp"/>
<div style="padding:24px 16px;max-width:560px;margin:auto;background:#fff;border-radius:20px">
  <h1>Thêm sản phẩm</h1>
  <form action="${pageContext.request.contextPath}/insert" method="post" enctype="multipart/form-data">
    <label>Tên sản phẩm</label>
    <input name="name" placeholder="Tên sản phẩm" required style="width:100%">
    <label>Giá (đ)</label>
    <input type="number" name="price" placeholder="Giá" required style="width:100%">
    <label>Ảnh sản phẩm</label>
    <input type="file" name="imageFile" accept="image/*">
    <label>Mô tả</label>
    <textarea name="description" rows="4" placeholder="Mô tả sản phẩm..." style="width:100%"></textarea>
    <label>Danh mục</label>
    <select name="categoryId" style="width:100%">
      <c:forEach var="c" items="${categories}">
        <option value="${c.id}">${c.name}</option>
      </c:forEach>
    </select>
    <label>Tồn kho</label>
    <input type="number" name="stock" value="10" style="width:100%">
    <button class="btn-pink" type="submit" style="width:100%;margin-top:16px">Thêm sản phẩm</button>
  </form>
</div>
<jsp:include page="/inc/footer.jsp"/>