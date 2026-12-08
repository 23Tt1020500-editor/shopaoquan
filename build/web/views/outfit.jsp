<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<fmt:setLocale value="vi_VN"/>
<jsp:include page="/inc/header.jsp"/>
<jsp:include page="/inc/navbar.jsp"/>
<div style="max-width:900px;margin:24px auto;padding:0 16px">
  <h1>Phối đồ theo yêu cầu</h1>
  <p style="color:#666">Chọn dịp mặc với ngân sách, shop sẽ gợi ý cho bạn 1 bộ đồ vừa ý.</p>
  <form id="outfitForm" action="${pageContext.request.contextPath}/outfit" method="get" style="background:#fff;border-radius:16px;padding:20px;box-shadow:0 4px 16px rgba(0,0,0,.06);display:flex;gap:12px;align-items:end;flex-wrap:wrap;margin-bottom:20px">
    <div>
      <label style="display:block;font-size:13px;color:#666;margin-bottom:4px">Dịp mặc</label>
      <select name="occasion" style="padding:10px;border:1px solid #DCE8DE;border-radius:10px">
        <option value="Đi làm" ${occasion == 'Đi làm' ? 'selected' : ''}>Đi làm</option>
        <option value="Đi chơi" ${occasion == 'Đi chơi' ? 'selected' : ''}>Đi chơi</option>
        <option value="Dự tiệc" ${occasion == 'Dự tiệc' ? 'selected' : ''}>Dự tiệc</option>
        <option value="Thể thao" ${occasion == 'Thể thao' ? 'selected' : ''}>Thể thao</option>
      </select>
    </div>
    <div>
      <label style="display:block;font-size:13px;color:#666;margin-bottom:4px">Ngân sách (cả bộ)</label>
      <select name="budget" style="padding:10px;border:1px solid #DCE8DE;border-radius:10px">
        <option value="0" ${budget == '0' ? 'selected' : ''}>Không giới hạn</option>
        <option value="1000000" ${budget == '1000000' ? 'selected' : ''}>Dưới 1.000.000đ</option>
        <option value="1500000" ${budget == '1500000' ? 'selected' : ''}>Dưới 1.500.000đ</option>
        <option value="2000000" ${budget == '2000000' ? 'selected' : ''}>Dưới 2.000.000đ</option>
      </select>
    </div>
    <div>
      <label style="display:block;font-size:13px;color:#666;margin-bottom:4px">Size</label>
      <select name="size" id="outfitSize" style="padding:10px;border:1px solid #DCE8DE;border-radius:10px">
        <option ${size == 'S' ? 'selected' : ''}>S</option>
        <option ${size == 'M' ? 'selected' : ''}>M</option>
        <option ${size == 'L' ? 'selected' : ''}>L</option>
        <option ${size == 'XL' ? 'selected' : ''}>XL</option>
        <option ${size == 'XXL' ? 'selected' : ''}>XXL</option>
      </select>
    </div>
    <button type="submit" style="background:#2E4B3A;color:#fff;border:0;padding:10px 22px;border-radius:999px;cursor:pointer;font-weight:700">Gợi ý bộ đồ</button>
  </form>
  <c:if test="${noOutfit}">
    <p>Hiện shop chưa có đủ sản phẩm để phối bộ này, bạn thử dịp khác nhé.</p>
  </c:if>
  <c:if test="${not empty top}">
    <c:if test="${overBudget}">
      <p style="background:#FFF7E6;border:1px solid #F5D9A0;border-radius:8px;padding:10px 16px">Không có bộ nào trong ngân sách của bạn, đây là bộ rẻ nhất shop có.</p>
    </c:if>
    <div style="display:flex;gap:16px;flex-wrap:wrap;justify-content:center">
      <div style="flex:0 1 380px;max-width:420px;background:#fff;border-radius:16px;padding:16px;box-shadow:0 4px 16px rgba(0,0,0,.06);text-align:center">
        <a href="${pageContext.request.contextPath}/product-detail?id=${top.id}">
          <img src="${pageContext.request.contextPath}/assets/images/${top.image}" style="width:100%;height:300px;object-fit:cover;border-radius:12px">
        </a>
        <h3 style="margin:12px 0 4px"><a href="${pageContext.request.contextPath}/product-detail?id=${top.id}" style="color:#111;text-decoration:none">${top.name}</a></h3>
        <p style="margin:0;color:#2E4B3A;font-weight:700"><fmt:formatNumber value="${top.price}" pattern="#,##0"/>đ</p>
      </div>
      <c:if test="${not empty bottom}">
        <div style="display:flex;align-items:center;justify-content:center;font-size:28px;font-weight:800;color:#2E4B3A">+</div>
        <div style="flex:0 1 380px;max-width:420px;background:#fff;border-radius:16px;padding:16px;box-shadow:0 4px 16px rgba(0,0,0,.06);text-align:center">
          <a href="${pageContext.request.contextPath}/product-detail?id=${bottom.id}">
            <img src="${pageContext.request.contextPath}/assets/images/${bottom.image}" style="width:100%;height:300px;object-fit:cover;border-radius:12px">
          </a>
          <h3 style="margin:12px 0 4px"><a href="${pageContext.request.contextPath}/product-detail?id=${bottom.id}" style="color:#111;text-decoration:none">${bottom.name}</a></h3>
          <p style="margin:0;color:#2E4B3A;font-weight:700"><fmt:formatNumber value="${bottom.price}" pattern="#,##0"/>đ</p>
        </div>
      </c:if>
    </div>
    <div style="background:#fff;border-radius:16px;padding:16px 20px;margin-top:16px;text-align:center;box-shadow:0 4px 16px rgba(0,0,0,.06)">
      <p style="margin:0 0 12px"><c:choose><c:when test="${not empty bottom}">Tổng cả bộ</c:when><c:otherwise>Giá</c:otherwise></c:choose> (size ${size}): <b style="font-size:20px;color:#2E4B3A"><fmt:formatNumber value="${total}" pattern="#,##0"/>đ</b></p>
      <button type="button" onclick="addOutfitToCart()" style="background:#2E4B3A;color:#fff;border:0;padding:12px 28px;border-radius:999px;cursor:pointer;font-weight:700;margin-right:8px"><c:choose><c:when test="${not empty bottom}">Thêm cả bộ vào giỏ</c:when><c:otherwise>Thêm vào giỏ</c:otherwise></c:choose></button>
      <button type="button" onclick="document.getElementById('outfitForm').submit()" style="background:#fff;color:#2E4B3A;border:1px solid #2E4B3A;padding:12px 28px;border-radius:999px;cursor:pointer;font-weight:700">Đổi bộ khác</button>
    </div>
    <div id="outfitToast" style="display:none;position:fixed;bottom:24px;left:50%;transform:translateX(-50%);background:#2E4B3A;color:#fff;padding:12px 24px;border-radius:999px;z-index:999;box-shadow:0 4px 16px rgba(0,0,0,.2)"></div>
    <script>
    function addOutfitToCart() {
      if (!window.isLoggedIn) {
        showOutfitToast('Bạn cần đăng nhập để thêm vào giỏ hàng');
        setTimeout(function(){ window.location.href = '${pageContext.request.contextPath}/login'; }, 1200);
        return;
      }
      var size = document.getElementById('outfitSize').value;
      var key = 'cart_' + window.currentUserId;
      var cart = [];
      try { cart = JSON.parse(localStorage.getItem(key)) || []; } catch (e) { cart = []; }
      var items = [
        {id: ${top.id}, name: '${top.name}', price: ${top.price}, image: '${top.image}'}
        <c:if test="${not empty bottom}">,
        {id: ${bottom.id}, name: '${bottom.name}', price: ${bottom.price}, image: '${bottom.image}'}</c:if>
      ];
      items.forEach(function(it) {
        var found = null;
        for (var i = 0; i < cart.length; i++) {
          if (cart[i].id == it.id && cart[i].size == size) { found = cart[i]; break; }
        }
        if (found) { found.qty = (found.qty || 1) + 1; }
        else { cart.push({id: it.id, name: it.name, price: it.price, image: it.image, size: size, qty: 1}); }
      });
      localStorage.setItem(key, JSON.stringify(cart));
      var count = 0;
      cart.forEach(function(c){ count += (c.qty || 1); });
      var cc = document.getElementById('cart-count');
      if (cc) cc.textContent = count;
      showOutfitToast(items.length > 1 ? 'Đã thêm cả bộ vào giỏ hàng' : 'Đã thêm vào giỏ hàng');
    }
    function showOutfitToast(msg) {
      var t = document.getElementById('outfitToast');
      t.textContent = msg;
      t.style.display = 'block';
      setTimeout(function(){ t.style.display = 'none'; }, 2000);
    }
    </script>
  </c:if>
</div>
<jsp:include page="/inc/footer.jsp"/>