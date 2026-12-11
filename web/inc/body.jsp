<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<fmt:setLocale value="vi_VN"/>
<style>
.cart-btn{width:38px;height:38px;border-radius:50%;border:1px solid #ddd;background:#fff;font-size:18px;line-height:1;cursor:pointer;display:inline-flex;align-items:center;justify-content:center;transition:all .2s ease;padding:0;flex-shrink:0}
.cart-btn:hover{border-color:#2E4B3A;background:#EAF0EB}
</style>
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
          <div style="display:flex;gap:8px;align-items:center;margin-top:8px">
            <button class="btn-pink" data-id="${p.id}" data-name="${p.name}" data-price="${p.price}" data-image="${pageContext.request.contextPath}/assets/images/${p.image}" onclick="buyNow(this.getAttribute('data-id'), this.getAttribute('data-name'), this.getAttribute('data-price'), this.getAttribute('data-image'))" style="flex:1">Mua ngay</button>
            <button class="cart-btn" title="Thêm vào giỏ" data-id="${p.id}" data-name="${p.name}" data-price="${p.price}" data-image="${pageContext.request.contextPath}/assets/images/${p.image}" onclick="addToCart(this.getAttribute('data-id'), this.getAttribute('data-name'), this.getAttribute('data-price'), this.getAttribute('data-image'))">🛒</button>
            <button class="fav-btn" data-id="${p.id}" onclick="toggleFavorite(${p.id}, this)">♡</button>
          </div>
        </c:if>
        <c:if test="${p.stock <= 0}">
          <p style="color:red;font-weight:700">Hết hàng</p>
          <div style="display:flex;gap:8px;align-items:center;margin-top:8px">
            <button class="btn-pink" disabled style="opacity:.5;cursor:not-allowed;flex:1">Hết hàng</button>
            <button class="fav-btn" data-id="${p.id}" onclick="toggleFavorite(${p.id}, this)">♡</button>
          </div>
        </c:if>
      </div>
    </div>
  </c:forEach>
</div>
<script>
function buyNow(id, name, price, image) {
  if (!window.isLoggedIn) {
    addToCart(id, name, price, image);
    return;
  }
  addToCart(id, name, price, image);
  setTimeout(function() {
    window.location.href = '${pageContext.request.contextPath}/checkout';
  }, 300);
}
</script>