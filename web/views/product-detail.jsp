<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<fmt:setLocale value="vi_VN"/>
<jsp:include page="/inc/header.jsp"/>
<jsp:include page="/inc/navbar.jsp"/>
<div style="padding:16px 40px 0"><a href="javascript:history.back()">← Quay lại trang trước</a></div>
<div style="padding:24px 40px;display:flex;gap:40px;flex-wrap:wrap">
  <div style="flex:1;min-width:300px">
    <img src="${pageContext.request.contextPath}/assets/images/${product.image}" alt="${product.name}" style="width:100%;max-width:500px;border-radius:24px;object-fit:cover">
  </div>
  <div style="flex:1;min-width:300px">
    <h1>${product.name}</h1>
    <p class="price" style="font-size:26px"><fmt:formatNumber value="${product.price}" pattern="#,##0"/>đ</p>
    <p>${product.description}</p>
    <label>Chọn size</label>
    <select id="size" style="padding:10px 16px;border-radius:12px">
      <option value="S" ${product.stockS <= 0 ? 'disabled' : ''}>S</option>
      <option value="M" ${product.stockM <= 0 ? 'disabled' : ''}>M</option>
      <option value="L" ${product.stockL <= 0 ? 'disabled' : ''} selected>L</option>
      <option value="XL" ${product.stockXl <= 0 ? 'disabled' : ''}>XL</option>
      <option value="XXL" ${product.stockXxl <= 0 ? 'disabled' : ''}>XXL</option>
    </select>
    <p>Tổng còn: ${product.stock} sản phẩm</p>
    <div style="display:flex;gap:12px;margin-top:16px;align-items:center">
      <button class="btn-pink" onclick="addToCart(${product.id}, '${product.name}', ${product.price}, '${pageContext.request.contextPath}/assets/images/${product.image}', document.getElementById('size').value)">Thêm vào giỏ</button>
      <button class="btn-pink" style="background:#22382C" onclick="buyNow()">Mua ngay</button>
      <button class="fav-btn" data-id="${product.id}" data-name="${product.name}" data-price="${product.price}" data-image="${pageContext.request.contextPath}/assets/images/${product.image}" onclick="toggleFavorite(${product.id}, this)">♡</button>
    </div>
    <h3 style="margin-top:24px">Bảng kích thước size</h3>
    <c:if test="${product.categoryId == 3}">
    <table class="admin-table">
      <tr><th>Size</th><th>Eo (cm)</th><th>Mông (cm)</th><th>Dài quần (cm)</th></tr>
      <tr><td>S</td><td>68</td><td>88</td><td>95</td></tr>
      <tr><td>M</td><td>72</td><td>92</td><td>97</td></tr>
      <tr><td>L</td><td>76</td><td>96</td><td>99</td></tr>
      <tr><td>XL</td><td>80</td><td>100</td><td>101</td></tr>
      <tr><td>XXL</td><td>84</td><td>104</td><td>103</td></tr>
    </table>
    </c:if>
    <c:if test="${product.categoryId != 3}">
    <table class="admin-table">
      <tr><th>Size</th><th>Vai (cm)</th><th>Ngực (cm)</th><th>Dài áo (cm)</th></tr>
      <tr><td>S</td><td>40</td><td>96</td><td>66</td></tr>
      <tr><td>M</td><td>42</td><td>100</td><td>68</td></tr>
      <tr><td>L</td><td>44</td><td>104</td><td>70</td></tr>
      <tr><td>XL</td><td>46</td><td>108</td><td>72</td></tr>
      <tr><td>XXL</td><td>48</td><td>112</td><td>74</td></tr>
    </table>
    </c:if>
  </div>
</div>
<div style="padding:0 40px 40px">
  <h2>Đánh giá sản phẩm</h2>
  <c:if test="${empty reviews}"><p>Chưa có đánh giá nào.</p></c:if>
  <c:forEach var="r" items="${reviews}">
    <p>${r}</p>
  </c:forEach>
  <c:if test="${canReview}">
    <form action="${pageContext.request.contextPath}/review" method="post" style="max-width:560px">
      <input type="hidden" name="productId" value="${product.id}">
      <label>Đánh giá của bạn</label>
      <select name="rating"><option value="5">5 sao</option><option value="4">4 sao</option><option value="3">3 sao</option><option value="2">2 sao</option><option value="1">1 sao</option></select>
      <label>Nhận xét</label>
      <textarea name="comment" rows="3" placeholder="Viết nhận xét của bạn..."></textarea>
      <button class="btn-pink" type="submit">Gửi đánh giá</button>
    </form>
  </c:if>
  <c:if test="${!canReview}">
    <p>Bạn chỉ có thể đánh giá sau khi đơn hàng giao thành công nhé.</p>
  </c:if>
</div>
<jsp:include page="/inc/footer.jsp"/>
<script>window.currentProduct = '${product.name}';</script>
<script>
function buyNow(){
  addToCart(${product.id}, '${product.name}', ${product.price}, '${pageContext.request.contextPath}/assets/images/${product.image}', document.getElementById('size').value);
  setTimeout(function(){ window.location.href = '${pageContext.request.contextPath}/checkout'; }, 300);
}
</script>