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
    <div class="payment-option"><input type="radio" name="payment" value="COD" checked onclick="showPay('COD')"> COD - Thanh toán khi nhận hàng</div>
    <div class="payment-option"><input type="radio" name="payment" value="MOMO" onclick="showPay('MOMO')"> MoMo - Ví MoMo của bạn</div>
    <div id="momo-fields" style="display:none">
      <label>Số điện thoại ví MoMo của bạn</label>
      <input name="momoNumber" placeholder="Ví dụ: 0901234567">
      <p>Tiền sẽ tự động chuyển vào tài khoản shop sau khi bạn bấm Đặt hàng.</p>
    </div>
    <div class="payment-option"><input type="radio" name="payment" value="BANK" onclick="showPay('BANK')"> Ngân hàng - Tài khoản ngân hàng của bạn</div>
    <div id="bank-fields" style="display:none">
      <label>Tên ngân hàng</label>
      <input name="bankName" placeholder="Ví dụ: Vietcombank">
      <label>Số tài khoản của bạn</label>
      <input name="bankNumber" placeholder="Số tài khoản ngân hàng của bạn">
      <p>Tiền sẽ tự động chuyển vào tài khoản shop sau khi bạn bấm Đặt hàng.</p>
    </div>
    <script>
    function showPay(v){
      document.getElementById("momo-fields").style.display = v === "MOMO" ? "block" : "none";
      document.getElementById("bank-fields").style.display = v === "BANK" ? "block" : "none";
    }
    </script>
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
document.getElementById("checkout-form").addEventListener("submit", function(){
  let cart = JSON.parse(localStorage.getItem("cart_" + (window.currentUserId || "guest")) || "[]");
  let subtotal = cart.reduce((s,i)=>s+i.price*i.qty,0);
  document.getElementById("order-subtotal").value = subtotal;
  cart.forEach(function(i){
    let f = document.getElementById("checkout-form");
    f.insertAdjacentHTML("beforeend", '<input type="hidden" name="productId" value="' + i.id + '"><input type="hidden" name="productName" value="' + i.name + '"><input type="hidden" name="price" value="' + i.price + '"><input type="hidden" name="qty" value="' + i.qty + '"><input type="hidden" name="size" value="' + i.size + '">');
  });
});
</script>