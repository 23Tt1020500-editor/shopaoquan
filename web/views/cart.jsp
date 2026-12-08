<%@page contentType="text/html" pageEncoding="UTF-8"%>
<jsp:include page="/inc/header.jsp"/>
<jsp:include page="/inc/navbar.jsp"/>
<div style="padding:24px 32px;max-width:800px;margin:auto">
  <h1>Giỏ hàng của bạn</h1>
  <div id="cart-list"></div>
  <p style="font-size:20px">Tổng tiền: <b id="cart-total">0đ</b></p>
  <a href="${pageContext.request.contextPath}/checkout"><button class="btn-pink">Thanh toán</button></a>
</div>
<jsp:include page="/inc/footer.jsp"/>