<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<fmt:setLocale value="vi_VN"/>
<style>
.products{display:grid;grid-template-columns:repeat(auto-fill,minmax(240px,1fr));gap:20px;padding:20px;max-width:1200px;margin:0 auto}
.product-card{background:#fff;border-radius:16px;overflow:hidden;box-shadow:0 2px 10px rgba(0,0,0,.08);padding-bottom:14px}
.product-card img{width:100%;height:280px;object-fit:cover;display:block}
.product-card h3{font-size:16px;margin:12px 14px 4px;color:#22382C}
.product-card .price{font-size:17px;font-weight:700;color:#2E4B3A;margin:4px 14px}
.product-card .stock{font-size:14px;color:#666;margin:4px 14px 10px}
.product-card .btn-row{display:flex;gap:8px;align-items:center;padding:0 14px}
.btn-pink{flex:1;background:#2E4B3A;color:#fff;border:0;border-radius:12px;padding:11px 0;font-size:15px;font-weight:700;cursor:pointer}
.btn-pink:disabled{background:#999;cursor:default}
.cart-icon-btn{width:44px;height:44px;border-radius:50%;border:1px solid #2E4B3A;background:#fff;font-size:18px;cursor:pointer;flex:none}
</style>
<div class="products">
  <c:forEach var="p" items="${products}">
    <div class="product-card" data-category="${p.categoryId}">
      <a href="${pageContext.request.contextPath}/product-detail?id=${p.id}">
        <img src="${pageContext.request.contextPath}/assets/images/${p.image}" alt="${p.name}">
      </a>
      <h3>${p.name}</h3>
      <p class="price"><fmt:formatNumber value="${p.price}" pattern="#,##0"/>đ</p>
      <c:choose>
        <c:when test="${p.stock > 0}">
          <p class="stock">Còn ${p.stock} sản phẩm</p>
          <div class="btn-row">
            <button class="btn-pink" onclick="buyNow(${p.id}, '${p.name}', ${p.price}, '${pageContext.request.contextPath}/assets/images/${p.image}')">Mua ngay</button>
            <button class="cart-icon-btn" onclick="addToCart(${p.id}, '${p.name}', ${p.price}, '${pageContext.request.contextPath}/assets/images/${p.image}')">🛒</button>
            <button class="fav-btn" data-id="${p.id}" data-name="${p.name}" data-price="${p.price}" data-image="${pageContext.request.contextPath}/assets/images/${p.image}" onclick="toggleFavorite(${p.id}, this)">♡</button>
          </div>
        </c:when>
        <c:otherwise>
          <p class="stock">Hết hàng</p>
          <div class="btn-row">
            <button class="btn-pink" disabled>Hết hàng</button>
            <button class="fav-btn" data-id="${p.id}" data-name="${p.name}" data-price="${p.price}" data-image="${pageContext.request.contextPath}/assets/images/${p.image}" onclick="toggleFavorite(${p.id}, this)">♡</button>
          </div>
        </c:otherwise>
      </c:choose>
    </div>
  </c:forEach>
</div>
<div id="sizeModal" style="display:none;position:fixed;inset:0;background:rgba(0,0,0,.45);z-index:9999;align-items:center;justify-content:center">
  <div style="background:#fff;border-radius:20px;padding:24px;width:320px;max-width:90%;text-align:center">
    <h3 id="sizeModalName" style="margin:0 0 6px"></h3>
    <p style="color:#666;margin:0 0 16px">Chọn size trước khi đặt hàng nhé</p>
    <div style="display:flex;gap:8px;justify-content:center;flex-wrap:wrap">
      <button onclick="confirmBuyNow('S')" style="min-width:52px;padding:10px 0;border:1px solid #2E4B3A;border-radius:12px;background:#fff;color:#2E4B3A;font-weight:700;cursor:pointer">S</button>
      <button onclick="confirmBuyNow('M')" style="min-width:52px;padding:10px 0;border:1px solid #2E4B3A;border-radius:12px;background:#fff;color:#2E4B3A;font-weight:700;cursor:pointer">M</button>
      <button onclick="confirmBuyNow('L')" style="min-width:52px;padding:10px 0;border:1px solid #2E4B3A;border-radius:12px;background:#fff;color:#2E4B3A;font-weight:700;cursor:pointer">L</button>
      <button onclick="confirmBuyNow('XL')" style="min-width:52px;padding:10px 0;border:1px solid #2E4B3A;border-radius:12px;background:#fff;color:#2E4B3A;font-weight:700;cursor:pointer">XL</button>
      <button onclick="confirmBuyNow('XXL')" style="min-width:52px;padding:10px 0;border:1px solid #2E4B3A;border-radius:12px;background:#fff;color:#2E4B3A;font-weight:700;cursor:pointer">XXL</button>
    </div>
    <button onclick="closeSizeModal()" style="margin-top:16px;background:none;border:0;color:#666;cursor:pointer">Hủy</button>
  </div>
</div>
<script>
var buyNowProduct = null;
function buyNow(id, name, price, image){
  if (!window.isLoggedIn) { addToCart(id, name, price, image); return; }
  buyNowProduct = {id: id, name: name, price: price, image: image};
  document.getElementById('sizeModalName').textContent = name;
  document.getElementById('sizeModal').style.display = 'flex';
}
function closeSizeModal(){
  document.getElementById('sizeModal').style.display = 'none';
  buyNowProduct = null;
}
function confirmBuyNow(size){
  if (!buyNowProduct) return;
  addToCart(buyNowProduct.id, buyNowProduct.name, buyNowProduct.price, buyNowProduct.image, size);
  closeSizeModal();
  setTimeout(function(){ window.location.href = '${pageContext.request.contextPath}/checkout'; }, 300);
}
</script>