<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<fmt:setLocale value="vi_VN"/>
<div class="product-grid">
  <c:forEach var="p" items="${products}">
    <div class="product-card" data-category="${p.categoryId}">
      <a href="${pageContext.request.contextPath}/product-detail?id=${p.id}">
        <img src="${pageContext.request.contextPath}/assets/images/${p.image}" alt="${p.name}">
      </a>
      <div class="info">
        <h3>${p.name}</h3>
        <p class="price"><fmt:formatNumber value="${p.price}" pattern="#,##0"/>đ</p>
        <c:if test="${p.stock > 0}">
          <p>Còn ${p.stock} sản phẩm</p>
          <button class="btn-pink" data-id="${p.id}" data-name="${p.name}" data-price="${p.price}" data-image="${pageContext.request.contextPath}/assets/images/${p.image}" onclick="addToCart(this.getAttribute('data-id'), this.getAttribute('data-name'), this.getAttribute('data-price'), this.getAttribute('data-image'))">Thêm vào giỏ</button>
        </c:if>
        <c:if test="${p.stock <= 0}">
          <p style="color:red;font-weight:700">Hết hàng</p>
          <button class="btn-pink" disabled style="opacity:.5;cursor:not-allowed">Hết hàng</button>
        </c:if>
        <button class="fav-btn" data-id="${p.id}" onclick="toggleFavorite(${p.id}, this)">Yêu thích</button>
      </div>
    </div>
  </c:forEach>
</div>