<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<fmt:setLocale value="vi_VN"/>
<jsp:include page="/inc/header.jsp"/>
<jsp:include page="/inc/navbar.jsp"/>
<div style="padding:24px 40px">
  <h1>Đơn hàng của tôi</h1>
  <c:if test="${empty orders}"><p>Bạn chưa có đơn hàng nào.</p></c:if>
  <c:if test="${not empty orders}">
  <div style="overflow-x:auto">
  <table class="admin-table">
    <tr><th>Mã đơn</th><th>Ngày đặt</th><th>Tổng tiền</th><th>Thanh toán</th><th>Trạng thái</th><th></th></tr>
    <c:forEach var="o" items="${orders}">
      <tr>
        <td>#${o.id}</td>
        <td><fmt:formatDate value="${o.createdAt}" pattern="dd/MM/yyyy HH:mm"/></td>
        <td><fmt:formatNumber value="${o.total}" pattern="#,##0"/>đ</td>
        <td>${o.paymentMethod}</td>
        <td>${o.status}</td>
        <td style="white-space:nowrap">
          <a href="${pageContext.request.contextPath}/order-detail?id=${o.id}">Chi tiết</a>
          <c:if test="${o.status == 'Chờ xác nhận'}"> | <a href="${pageContext.request.contextPath}/cancel-order?id=${o.id}">Hủy đơn</a></c:if>
          <c:if test="${o.status == 'Đã giao'}"> | <a href="${pageContext.request.contextPath}/order-detail?id=${o.id}#danhgia">Đánh giá</a> | <a href="${pageContext.request.contextPath}/order-detail?id=${o.id}">Hoàn hàng</a></c:if>
        </td>
      </tr>
    </c:forEach>
  </table>
  </div>
  </c:if>
</div>
<jsp:include page="/inc/footer.jsp"/>
<script>
if(new URLSearchParams(location.search).get("ordered") === "1"){
  localStorage.removeItem("cart_" + (window.currentUserId || "guest"));
  if(typeof cart !== "undefined") cart.length = 0;
  if(typeof updateCartCount === "function") updateCartCount();
}
</script>