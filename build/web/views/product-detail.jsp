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
  <h2 style="margin-bottom:4px">Đánh giá sản phẩm</h2>
  <c:if test="${empty reviews}">
    <p style="color:#666">Chưa có đánh giá nào. Hãy là người đầu tiên đánh giá sản phẩm này nhé.</p>
  </c:if>
  <c:forEach var="r" items="${reviews}">
    <div style="background:#fff;border-radius:16px;padding:16px 20px;margin-top:12px;box-shadow:0 2px 10px rgba(0,0,0,.05);max-width:720px">
      <div style="display:flex;align-items:center;gap:10px;flex-wrap:wrap">
        <div style="font-weight:700"><c:out value="${not empty r.userName ? r.userName : 'Khách hàng'}"/></div>
        <div style="font-size:15px">
          <c:forEach begin="1" end="5" var="s">
            <c:choose>
              <c:when test="${s <= r.rating}"><span style="color:#F5A623">★</span></c:when>
              <c:otherwise><span style="color:#ddd">★</span></c:otherwise>
            </c:choose>
          </c:forEach>
        </div>
      </div>
      <c:if test="${not empty r.comment}">
        <p style="margin:10px 0 0"><c:out value="${r.comment}"/></p>
      </c:if>
      <c:if test="${not empty r.image}">
        <img src="${pageContext.request.contextPath}/assets/reviews/${r.image}" style="max-width:220px;border-radius:12px;margin-top:10px">
      </c:if>
      <c:if test="${not empty r.video}">
        <video src="${pageContext.request.contextPath}/assets/reviews/${r.video}" controls style="max-width:320px;border-radius:12px;margin-top:10px;display:block"></video>
      </c:if>
    </div>
  </c:forEach>
  <c:if test="${canReview}">
    <form action="${pageContext.request.contextPath}/review" method="post" enctype="multipart/form-data" style="background:#fff;border-radius:16px;padding:20px 24px;margin-top:20px;box-shadow:0 4px 16px rgba(0,0,0,.06);max-width:560px">
      <h3 style="margin-top:0">${not empty myReview ? 'Sửa đánh giá của bạn' : 'Viết đánh giá của bạn'}</h3>
      <c:if test="${not empty myReview}">
        <p style="color:#666;font-size:14px;margin-top:0">Bạn đã đánh giá sản phẩm này rồi, bạn có thể sửa lại đánh giá của mình bên dưới.</p>
      </c:if>
      <input type="hidden" name="productId" value="${product.id}">
      <label style="font-weight:700;display:block;margin-bottom:6px">Đánh giá của bạn</label>
      <select name="rating" style="width:100%;padding:10px;border:1px solid #DCE8DE;border-radius:12px;margin-bottom:12px">
        <option value="5" ${myReview.rating == 5 ? 'selected' : ''}>5 sao - Rất hài lòng</option>
        <option value="4" ${myReview.rating == 4 ? 'selected' : ''}>4 sao - Hài lòng</option>
        <option value="3" ${myReview.rating == 3 ? 'selected' : ''}>3 sao - Bình thường</option>
        <option value="2" ${myReview.rating == 2 ? 'selected' : ''}>2 sao - Không hài lòng</option>
        <option value="1" ${myReview.rating == 1 ? 'selected' : ''}>1 sao - Rất tệ</option>
      </select>
      <label style="font-weight:700;display:block;margin-bottom:6px">Nhận xét</label>
      <textarea name="comment" rows="3" placeholder="Viết nhận xét của bạn..." style="width:100%;padding:10px;border:1px solid #DCE8DE;border-radius:12px;margin-bottom:12px"><c:out value="${myReview.comment}"/></textarea>
      <label style="font-weight:700;display:block;margin-bottom:6px">Ảnh feedback (không bắt buộc)</label>
      <c:if test="${not empty myReview.image}">
        <img src="${pageContext.request.contextPath}/assets/reviews/${myReview.image}" style="max-width:140px;border-radius:12px;margin-bottom:8px;display:block">
        <p style="color:#666;font-size:13px;margin:0 0 8px">Để trống nếu muốn giữ ảnh cũ, chọn ảnh mới để thay.</p>
      </c:if>
      <input type="file" name="reviewImage" accept="image/*" style="width:100%;padding:10px;border:1px solid #DCE8DE;border-radius:12px;margin-bottom:12px">
      <label style="font-weight:700;display:block;margin-bottom:6px">Video feedback (không bắt buộc)</label>
      <c:if test="${not empty myReview.video}">
        <video src="${pageContext.request.contextPath}/assets/reviews/${myReview.video}" controls style="max-width:220px;border-radius:12px;margin-bottom:8px;display:block"></video>
        <p style="color:#666;font-size:13px;margin:0 0 8px">Để trống nếu muốn giữ video cũ, chọn video mới để thay.</p>
      </c:if>
      <input type="file" name="reviewVideo" accept="video/*" style="width:100%;padding:10px;border:1px solid #DCE8DE;border-radius:12px;margin-bottom:16px">
      <button class="btn-pink" type="submit" style="padding:12px 28px">${not empty myReview ? 'Cập nhật đánh giá' : 'Gửi đánh giá'}</button>
    </form>
  </c:if>
  <c:if test="${!canReview}">
    <p style="color:#666;margin-top:16px">Bạn chỉ có thể đánh giá sau khi đơn hàng giao thành công nhé.</p>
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