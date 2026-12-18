<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<jsp:include page="/inc/header.jsp"/>
<jsp:include page="/inc/navbar.jsp"/>
<div style="padding:24px 16px;max-width:560px;margin:auto">
  <form action="${pageContext.request.contextPath}/checkout" method="post" id="checkout-form">
    <h3>Thanh toán</h3>
    <c:if test="${not empty addresses}">
      <label>Địa chỉ đã lưu</label>
      <select id="saved-address" onchange="fillAddress(this.value)">
        <option value="">-- Chọn địa chỉ đã lưu --</option>
        <c:forEach var="a" items="${addresses}">
          <option value="${a}">${a}</option>
        </c:forEach>
      </select>
    </c:if>
    <label>Họ tên</label>
    <input name="name" placeholder="Họ tên người nhận" required>
    <label>Số điện thoại</label>
    <input name="phone" placeholder="Số điện thoại" required>
    <label>Địa chỉ giao hàng</label>
    <input name="address" placeholder="Địa chỉ giao hàng" required>
    <label>Phương thức thanh toán</label>
    <div class="payment-option"><input type="radio" name="payment" value="COD" checked> COD - Thanh toán khi nhận hàng</div>
    <div class="payment-option"><input type="radio" name="payment" value="QR"> Chuyển khoản QR - Quét mã QR của shop</div>
    <label>Mã voucher</label>
    <input name="voucherCode" placeholder="Nhập mã voucher" list="voucher-list">
    <datalist id="voucher-list">
      <c:forEach var="v" items="${myVouchers}"><option value="${v}"></option></c:forEach>
      <option value="GIAM10"></option>
      <option value="FREESHIP"></option>
      <option value="GIAM50K"></option>
      <option value="BLACKFRIDAY50"></option>
    </datalist>
    <p>Voucher của bạn: <c:forEach var="v" items="${myVouchers}"><b>${v}</b> </c:forEach> — CHAOMOI20 giảm 20% cho tài khoản mới, BLACKFRIDAY50 giảm 50% đơn từ 500.000đ.</p>
    <label><input type="checkbox" name="saveAddress" value="1"> Lưu địa chỉ này cho lần sau</label>
    <input type="hidden" name="subtotal" id="order-subtotal">
    <button class="btn-pink" type="submit">Đặt hàng</button>
  </form>
</div>
<div id="qr-modal" style="display:none;position:fixed;inset:0;background:rgba(0,0,0,.55);z-index:9999;align-items:center;justify-content:center">
  <div style="background:#fff;border-radius:16px;padding:24px;max-width:340px;width:90%;text-align:center">
    <h3 style="margin-top:0">Quét mã QR để thanh toán</h3>
    <img src="${pageContext.request.contextPath}/assets/images/qr-thanh-toan.jpg" alt="Mã QR thanh toán của shop" style="max-width:260px;width:100%;border-radius:12px">
    <p><b id="qr-amount"></b></p>
    <p>Quét mã bằng app ngân hàng hoặc MoMo, chuyển đúng số tiền của đơn hàng, rồi bấm xác nhận.</p>
    <button type="button" id="qr-confirm" class="btn-pink">Xác nhận đã thanh toán</button>
    <button type="button" id="qr-cancel" style="margin-top:10px;background:none;border:none;color:#666;cursor:pointer">Quay lại</button>
  </div>
</div>
<jsp:include page="/inc/footer.jsp"/>
<script>
function fillAddress(v){
  if(!v) return;
  let parts = v.split(" | ");
  if(parts.length >= 3){
    document.querySelector('input[name="name"]').value = parts[0];
    document.querySelector('input[name="phone"]').value = parts[1];
    document.querySelector('input[name="address"]').value = parts[2];
  }
}
let qrConfirmed = false;
let cartAppended = false;
document.getElementById("checkout-form").addEventListener("submit", function(e){
  let cart = JSON.parse(localStorage.getItem("cart_" + (window.currentUserId || "guest")) || "[]");
  let subtotal = cart.reduce((s,i)=>s+i.price*i.qty,0);
  document.getElementById("order-subtotal").value = subtotal;
  if(!cartAppended){
    cart.forEach(function(i){
      let f = document.getElementById("checkout-form");
      f.insertAdjacentHTML("beforeend", '<input type="hidden" name="productId" value="' + i.id + '"><input type="hidden" name="productName" value="' + i.name + '"><input type="hidden" name="price" value="' + i.price + '"><input type="hidden" name="qty" value="' + i.qty + '"><input type="hidden" name="size" value="' + i.size + '">');
    });
    cartAppended = true;
  }
  let pay = document.querySelector('input[name="payment"]:checked').value;
  if(pay === "QR" && !qrConfirmed){
    e.preventDefault();
    document.getElementById("qr-amount").textContent = "Tạm tính tiền hàng: " + subtotal.toLocaleString("vi-VN") + "đ";
    document.getElementById("qr-modal").style.display = "flex";
  }
});
document.getElementById("qr-confirm").addEventListener("click", function(){
  qrConfirmed = true;
  document.getElementById("qr-modal").style.display = "none";
  document.getElementById("checkout-form").requestSubmit();
});
document.getElementById("qr-cancel").addEventListener("click", function(){
  document.getElementById("qr-modal").style.display = "none";
});
</script>