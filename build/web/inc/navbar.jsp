<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<nav style="background:#2E4B3A;padding:12px 32px;display:flex;gap:20px;align-items:center;flex-wrap:wrap;justify-content:flex-end">
  <span style="display:flex;gap:8px;align-items:center">
    <input id="search-input" type="text" placeholder="Tìm áo, quần..." onkeydown="if(event.key==='Enter'){searchProducts();}" style="padding:8px 14px;border-radius:999px;border:0;outline:none">
    <button type="button" onclick="searchProducts()" style="padding:8px 16px;border-radius:999px;border:0;background:#fff;color:#2E4B3A;font-weight:700;cursor:pointer">Tìm kiếm</button>
  </span>
</nav>
<script>
// Tim kiem + loc danh muc o trang chu (tu chay, khong phu thuoc shop.js)
(function() {
  var params = new URLSearchParams(window.location.search);
  var catParam = params.get('category');
  window._currentCategory = catParam ? parseInt(catParam, 10) : 0;
  function norm(s) {
    return (s || '').toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g, '').replace(/đ/g, 'd');
  }
  function applyFilters() {
    var inp = document.getElementById('search-input');
    var q = norm(inp ? inp.value : '');
    var cat = window._currentCategory;
    var cards = document.querySelectorAll('.product-card');
    cards.forEach(function(card) {
      var h3 = card.querySelector('h3');
      var name = norm(h3 ? h3.textContent : '');
      var okName = !q || name.indexOf(q) !== -1;
      var okCat = (cat === 0 || cat === '0' || card.getAttribute('data-category') == cat);
      card.style.display = (okName && okCat) ? '' : 'none';
    });
  }
  window.searchProducts = function() { applyFilters(); };
  window.filterCategory = function(id, name) {
    window._currentCategory = id;
    applyFilters();
  };
  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', applyFilters);
  } else {
    applyFilters();
  }
})();
</script>