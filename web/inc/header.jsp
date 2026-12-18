<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
<style>
.fav-btn{width:38px;height:38px;border-radius:50%;border:1px solid #ddd;background:#fff;font-size:20px;line-height:1;cursor:pointer;color:#999;display:inline-flex;align-items:center;justify-content:center;transition:all .2s ease;padding:0}
.fav-btn:hover{border-color:#E53935;color:#E53935}
.fav-btn.active{color:#E53935;border-color:#E53935;background:#FDECEA}
</style>
<%
  int unreadNoti = 0;
  if (session.getAttribute("userId") != null) {
    try {
      java.sql.Connection c = data.dao.Database.getConnection();
      java.sql.PreparedStatement p = c.prepareStatement("SELECT COUNT(*) FROM notifications WHERE user_id=? AND is_read=0");
      p.setInt(1, (Integer) session.getAttribute("userId"));
      java.sql.ResultSet r = p.executeQuery();
      if (r.next()) unreadNoti = r.getInt(1);
      r.close(); p.close(); c.close();
    } catch (Exception e) {}
  }
%>
<header style="background:#2E4B3A;color:#fff">
  <div style="max-width:1200px;margin:0 auto;padding:12px 16px;display:flex;align-items:center;gap:20px;flex-wrap:wrap">
    <a href="${pageContext.request.contextPath}/home" style="color:#fff;text-decoration:none;font-size:22px;font-weight:800">Shop Áo Quần</a>
    <nav style="display:flex;gap:14px;align-items:center;flex-wrap:wrap;flex:1;font-size:14px">
      <a href="${pageContext.request.contextPath}/home" style="color:#fff;text-decoration:none">Trang chủ</a>
      <div style="position:relative;display:inline-block">
        <a id="header-cat-btn" href="javascript:void(0)" onclick="toggleHeaderCatMenu(event)" style="color:#fff;text-decoration:none">Danh mục ▾</a>
        <div id="header-cat-menu" style="display:none;position:absolute;top:130%;left:0;background:#fff;border-radius:12px;box-shadow:0 8px 30px rgba(0,0,0,.20);min-width:220px;overflow:hidden;z-index:100">
          <a href="${pageContext.request.contextPath}/home" style="display:block;padding:10px 16px;color:#2E4B3A;text-decoration:none;font-weight:700">Tất cả</a>
          <c:forEach var="c" items="${categories}">
            <a href="${pageContext.request.contextPath}/home?category=${c.id}" style="display:block;padding:10px 16px;color:#2E4B3A;text-decoration:none">${c.name}</a> 
          </c:forEach>
        </div>
      </div>
      <a href="${pageContext.request.contextPath}/views/favorites.jsp" style="color:#fff;text-decoration:none">SP yêu thích</a>
      <a href="${pageContext.request.contextPath}/my-orders" style="color:#fff;text-decoration:none">Đơn hàng</a>
      <a href="${pageContext.request.contextPath}/chat-page" style="color:#fff;text-decoration:none">Chat với shop</a>
      <a href="${pageContext.request.contextPath}/outfit" style="color:#fff;text-decoration:none">Phối đồ</a>
      <a href="${pageContext.request.contextPath}/notifications" style="color:#fff;text-decoration:none;position:relative">Thông báo
        <% if (unreadNoti > 0) { %>
          <span style="position:absolute;top:-8px;right:-14px;background:#E53935;color:#fff;font-size:11px;min-width:18px;height:18px;line-height:18px;text-align:center;border-radius:999px;padding:0 4px"><%= unreadNoti %></span>
        <% } %>
      </a>
    </nav>
    <div style="display:flex;gap:16px;align-items:center">
      <c:choose>
        <c:when test="${not empty sessionScope.userId}">
          <a href="${pageContext.request.contextPath}/profile" style="color:#fff;text-decoration:none">Xin chào, ${sessionScope.userName}</a>
          <a href="${pageContext.request.contextPath}/logout" style="color:#fff;text-decoration:none">Đăng xuất</a>
        </c:when>
        <c:otherwise>
          <a href="${pageContext.request.contextPath}/login" style="color:#fff;text-decoration:none">Đăng nhập</a>
          <a href="${pageContext.request.contextPath}/register" style="color:#fff;text-decoration:none">Đăng ký</a>
        </c:otherwise>
      </c:choose>
      <a href="${pageContext.request.contextPath}/views/cart.jsp" style="color:#fff;text-decoration:none">Giỏ hàng (<span id="cart-count">0</span>)</a>
    </div>
  </div>
</header>
<script>
function toggleHeaderCatMenu(e) {
  e.stopPropagation();
  var m = document.getElementById('header-cat-menu');
  if (m) m.style.display = (m.style.display === 'block') ? 'none' : 'block';
}
document.addEventListener('click', function() {
  var m = document.getElementById('header-cat-menu');
  if (m) m.style.display = 'none';
});
</script>
<script>
  window.isLoggedIn = ${not empty sessionScope.userId};
  window.currentUserId = ${empty sessionScope.userId ? 'null' : sessionScope.userId};
</script>
<script src="${pageContext.request.contextPath}/assets/js/cart.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/shop.js"></script>
<script>
// Sửa nút Yêu thích: tự định nghĩa lại cho chắc chắn, không phụ thuộc shop.js
(function() {
  function favKey() { return 'favorites_' + (window.currentUserId || 'guest'); }
  window.favKey = favKey;
  function getFavs() {
    try { return JSON.parse(localStorage.getItem(favKey())) || []; } catch (e) { return []; }
  }
  function saveFavs(f) { try { localStorage.setItem(favKey(), JSON.stringify(f)); } catch (e) {} }
  function favToast(msg) {
    var t = document.getElementById('favToast');
    if (!t) {
      t = document.createElement('div');
      t.id = 'favToast';
      t.style.cssText = 'display:none;position:fixed;bottom:24px;left:50%;transform:translateX(-50%);background:#2E4B3A;color:#fff;padding:12px 24px;border-radius:999px;z-index:9999;box-shadow:0 4px 16px rgba(0,0,0,.2)';
      document.body.appendChild(t);
    }
    t.textContent = msg;
    t.style.display = 'block';
    setTimeout(function(){ t.style.display = 'none'; }, 2000);
  }
  function getData(id, btn) {
    var d = {id: id, name: '', price: 0, image: ''};
    var card = (btn && btn.closest) ? btn.closest('.product-card') : null;
    var src = btn || card;
    if (src && src.dataset) {
      if (src.dataset.name) d.name = src.dataset.name;
      if (src.dataset.price) d.price = parseInt(src.dataset.price) || 0;
      if (src.dataset.image) d.image = src.dataset.image;
    }
    if (card && card.dataset) {
      if (!d.name && card.dataset.name) d.name = card.dataset.name;
      if (!d.price && card.dataset.price) d.price = parseInt(card.dataset.price) || 0;
      if (!d.image && card.dataset.image) d.image = card.dataset.image;
    }
    if (card) {
      if (!d.name) {
        var n = card.querySelector('h3') || card.querySelector('h2') || card.querySelector('.product-name');
        if (n) d.name = n.textContent.trim();
      }
      if (!d.price) {
        var p = card.querySelector('.price') || card.querySelector('.product-price');
        if (p) d.price = parseInt(p.textContent.replace(/[^0-9]/g, '')) || 0;
      }
      if (!d.image) {
        var im = card.querySelector('img');
        if (im) d.image = im.getAttribute('src') || '';
      }
    }
    return d;
  }
  window.toggleFavorite = function(id, btn) {
    var d = getData(id, btn);
    var favs = getFavs();
    var idx = -1;
    for (var i = 0; i < favs.length; i++) { if (favs[i].id == id) { idx = i; break; } }
    var isHeart = btn && btn.classList && btn.classList.contains('fav-btn');
    if (idx >= 0) {
      favs.splice(idx, 1);
      if (btn) {
        if (isHeart) { btn.textContent = '♡'; btn.classList.remove('active'); }
        else { btn.textContent = 'Yêu thích'; }
      }
      favToast('Đã bỏ yêu thích');
    } else {
      favs.push(d);
      if (btn) {
        if (isHeart) { btn.textContent = '♥'; btn.classList.add('active'); }
        else { btn.textContent = 'Đã yêu thích'; }
      }
      favToast('Đã yêu thích');
    }
    saveFavs(favs);
  };
  function markFavs() {
    var favs = getFavs();
    var ids = {};
    favs.forEach(function(f){ ids[f.id] = true; });
    var btns = document.querySelectorAll('.fav-btn[onclick*="toggleFavorite"]');
    btns.forEach(function(b) {
      var m = (b.getAttribute('onclick') || '').match(/toggleFavorite\((\d+)/);
      if (m && ids[m[1]]) { b.textContent = '♥'; b.classList.add('active'); }
    });
  }
  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', markFavs);
  else markFavs();
})();
</script>