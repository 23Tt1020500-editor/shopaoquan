<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<fmt:setLocale value="vi_VN"/>
<jsp:include page="/inc/header.jsp"/>
<jsp:include page="/inc/navbar.jsp"/>
<div style="max-width:900px;margin:24px auto;padding:0 16px">
  <c:if test="${empty order}">
    <p>Không tìm thấy đơn hàng.</p>
  </c:if>
  <c:if test="${not empty order}">
    <h1>Chi tiết đơn hàng #${order.id}</h1>
    <p>Người nhận: ${order.name} - ${order.phone}</p>
    <p>Địa chỉ: ${order.address}</p>
    <p>Ngày đặt: <fmt:formatDate value="${order.createdAt}" pattern="dd/MM/yyyy HH:mm"/></p>
    <p>Thanh toán: ${order.paymentMethod} | Trạng thái: <b>${order.status}</b></p>
    <c:if test="${not empty order.returnReason}">
      <p>Lý do hoàn hàng: ${order.returnReason}</p>
    </c:if>
    <c:if test="${not empty order.returnBank}">
      <p>Ngân hàng hoàn tiền: ${order.returnBank} - STK: ${order.returnAccount}</p>
    </c:if>
    <c:if test="${order.status == 'Đã hoàn tiền'}">
      <p>Đã hoàn tiền: <fmt:formatNumber value="${order.refundAmount}" pattern="#,##0"/>đ</p>
    </c:if>
    <c:if test="${not empty order.returnAdminNote}">
      <p>Ghi chú của shop: ${order.returnAdminNote}</p>
    </c:if>
    <c:if test="${sessionScope.userRole == 'Admin' && not empty history}">
      <div style="background:#fff;border-radius:16px;padding:16px 20px;margin-top:16px">
        <h3 style="margin-top:0">Lịch sử trạng thái</h3>
        <c:forEach var="h" items="${history}">
          <p><fmt:formatDate value="${h.createdAt}" pattern="dd/MM/yyyy HH:mm"/> — ${h.changedBy}: ${h.oldStatus} → ${h.newStatus}<c:if test="${not empty h.reason}"> (${h.reason})</c:if></p>
        </c:forEach>
      </div>
    </c:if>
    <c:set var="sub" value="0"/>
    <c:forEach var="d" items="${details}">
      <c:set var="sub" value="${sub + d.price * d.qty}"/>
    </c:forEach>
    <c:if test="${order.status == 'Đã giao'}">
      <h3 id="danhgia" style="margin-top:20px">Đánh giá sản phẩm</h3>
      <p style="color:#666;font-size:14px">Bạn đã nhận hàng rồi, hãy đánh giá sản phẩm để shop cải thiện nhé.</p>
    </c:if>
    <table id="danhgia" style="width:100%;border-collapse:collapse;background:#fff;border-radius:16px;overflow:hidden;margin-top:16px">
      <tr style="background:#2E4B3A;color:#fff">
        <th style="padding:12px;text-align:left">Sản phẩm</th>
        <th style="padding:12px">Size</th>
        <th style="padding:12px">Giá</th>
        <th style="padding:12px">SL</th>
        <th style="padding:12px">Thành tiền</th>
        <c:if test="${order.status == 'Đã giao'}"><th style="padding:12px">Đánh giá</th></c:if>
      </tr>
      <c:forEach var="d" items="${details}">
        <tr>
          <td style="padding:12px">${d.productName}</td>
          <td style="padding:12px;text-align:center">${d.size}</td>
          <td style="padding:12px;text-align:right"><fmt:formatNumber value="${d.price}" pattern="#,##0"/>đ</td>
          <td style="padding:12px;text-align:center">${d.qty}</td>
          <td style="padding:12px;text-align:right"><fmt:formatNumber value="${d.price * d.qty}" pattern="#,##0"/>đ</td>
          <c:if test="${order.status == 'Đã giao'}">
            <td style="padding:12px;text-align:center">
              <c:if test="${not empty d.productId}">
                <a href="${pageContext.request.contextPath}/product-detail?id=${d.productId}" style="display:inline-block;background:#2E4B3A;color:#fff;text-decoration:none;padding:8px 16px;border-radius:999px;font-weight:700;font-size:13px">Đánh giá</a>
              </c:if>
            </td>
          </c:if>
        </tr>
      </c:forEach>
    </table>
    <c:set var="ship" value="${sub >= 500000 ? 0 : 30000}"/>
    <c:set var="discount" value="${sub + ship - order.total}"/>
    <div style="background:#fff;border-radius:16px;padding:16px 20px;margin-top:16px">
      <p>Tiền sản phẩm: <fmt:formatNumber value="${sub}" pattern="#,##0"/>đ</p>
      <p>Phí ship: <fmt:formatNumber value="${ship}" pattern="#,##0"/>đ</p>
      <p>Voucher đã giảm: <fmt:formatNumber value="${discount}" pattern="#,##0"/>đ</p>
      <p><b>Tổng cộng: <fmt:formatNumber value="${order.total}" pattern="#,##0"/>đ</b></p>
    </div>
    <c:if test="${order.status == 'Chờ xác nhận'}">
      <a href="${pageContext.request.contextPath}/cancel-order?id=${order.id}" style="display:inline-block;background:#B3261E;color:#fff;text-decoration:none;padding:12px 24px;border-radius:999px;font-weight:700;margin-top:16px">Hủy đơn hàng</a>
    </c:if>
    <c:if test="${order.status == 'Đã giao'}">
      <form action="${pageContext.request.contextPath}/return-order" method="post" enctype="multipart/form-data" style="background:#fff;border-radius:16px;padding:24px;box-shadow:0 4px 16px rgba(0,0,0,.06);margin-top:20px">
        <label style="font-weight:700;display:block;margin-bottom:6px">Lý do hoàn hàng</label>
        <select name="returnReason" style="width:100%;padding:10px;border:1px solid #DCE8DE;border-radius:12px;margin-bottom:10px">
          <option>Giao sai sản phẩm</option>
          <option>Sản phẩm bị lỗi</option>
          <option>Sản phẩm khác mô tả</option>
        </select>
        <label style="font-weight:700;display:block;margin-bottom:6px">Ngân hàng hoàn tiền</label>
        <input type="text" name="returnBank" placeholder="VD: Vietcombank" required style="width:100%;padding:10px;border:1px solid #DCE8DE;border-radius:12px;margin-bottom:10px">
        <label style="font-weight:700;display:block;margin-bottom:6px">Số tài khoản nhận tiền hoàn (STK)</label>
        <input type="text" name="returnAccount" placeholder="Nhập số tài khoản" required style="width:100%;padding:10px;border:1px solid #DCE8DE;border-radius:12px;margin-bottom:10px">
        <label style="font-weight:700;display:block;margin-bottom:6px">Ảnh minh chứng (bắt buộc)</label>
        <input type="file" name="returnImage" accept="image/*" required style="width:100%;padding:10px;border:1px solid #DCE8DE;border-radius:12px;margin-bottom:10px">
        <label style="font-weight:700;display:block;margin-bottom:6px">Video bóc hàng (bắt buộc)</label>
        <input type="file" name="returnVideo" accept="video/*" required style="width:100%;padding:10px;border:1px solid #DCE8DE;border-radius:12px;margin-bottom:16px">
        <input type="hidden" name="id" value="${order.id}">
        <button type="submit" style="background:#2E4B3A;color:#fff;border:0;padding:12px 24px;border-radius:999px;cursor:pointer;font-weight:700">Gửi yêu cầu hoàn hàng</button>
      </form>
    </c:if>
    <p style="margin-top:20px"><c:choose>
      <c:when test="${sessionScope.userRole == 'Admin'}"><a href="${pageContext.request.contextPath}/admin/orders" style="color:#2E4B3A;font-weight:700">← Quay lại danh sách đơn hàng</a></c:when>
      <c:otherwise><a href="${pageContext.request.contextPath}/my-orders" style="color:#2E4B3A;font-weight:700">← Quay lại đơn hàng của tôi</a></c:otherwise>
    </c:choose></p>
  </c:if>
</div>
<jsp:include page="/inc/footer.jsp"/>