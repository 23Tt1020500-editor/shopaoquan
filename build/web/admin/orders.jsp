<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<fmt:setLocale value="vi_VN"/>
<jsp:include page="/admin/admin-header.jsp"/>
<h1>Quản lý đơn hàng</h1>
<c:if test="${param.done == '1'}">
  <p style="background:#DFF0E4;color:#2E4B3A;padding:10px 16px;border-radius:8px">Đã cập nhật trạng thái đơn hàng.</p>
</c:if>
<form action="${pageContext.request.contextPath}/admin/orders" method="get" style="background:#fff;border-radius:16px;padding:16px;box-shadow:0 4px 16px rgba(0,0,0,.06);margin-bottom:16px;display:flex;gap:10px;align-items:end;flex-wrap:wrap">
  <div>
    <label style="display:block;font-size:13px;color:#666;margin-bottom:4px">Trạng thái</label>
    <select name="status" style="padding:10px;border:1px solid #DCE8DE;border-radius:10px">
      <option value="">Tất cả</option>
      <option value="Chờ xác nhận" ${filterStatus == 'Chờ xác nhận' ? 'selected' : ''}>Chờ xác nhận</option>
      <option value="Đã xác nhận" ${filterStatus == 'Đã xác nhận' ? 'selected' : ''}>Đã xác nhận</option>
      <option value="Đang giao" ${filterStatus == 'Đang giao' ? 'selected' : ''}>Đang giao</option>
      <option value="Đã giao" ${filterStatus == 'Đã giao' ? 'selected' : ''}>Đã giao</option>
      <option value="Đã hủy" ${filterStatus == 'Đã hủy' ? 'selected' : ''}>Đã hủy</option>
      <option value="Yêu cầu hoàn hàng" ${filterStatus == 'Yêu cầu hoàn hàng' ? 'selected' : ''}>Yêu cầu hoàn hàng</option>
      <option value="Đã hoàn tiền" ${filterStatus == 'Đã hoàn tiền' ? 'selected' : ''}>Đã hoàn tiền</option>
    </select>
  </div>
  <div>
    <label style="display:block;font-size:13px;color:#666;margin-bottom:4px">Ngày đặt</label>
    <input type="date" name="date" value="${filterDate}" style="padding:10px;border:1px solid #DCE8DE;border-radius:10px">
  </div>
  <div>
    <label style="display:block;font-size:13px;color:#666;margin-bottom:4px">Mã đơn</label>
    <input type="text" name="code" value="${filterCode}" placeholder="VD: 25" style="padding:10px;border:1px solid #DCE8DE;border-radius:10px">
  </div>
  <button type="submit" style="background:#2E4B3A;color:#fff;border:0;padding:10px 22px;border-radius:999px;cursor:pointer;font-weight:700">Lọc</button>
  <a href="${pageContext.request.contextPath}/admin/orders" style="color:#2E4B3A;padding:10px">Xóa lọc</a>
</form>
<div style="background:#fff;border-radius:16px;padding:16px;box-shadow:0 4px 16px rgba(0,0,0,.06);overflow-x:auto">
<table style="width:100%;border-collapse:collapse">
  <tr style="background:#2E4B3A;color:#fff">
    <th style="padding:12px;text-align:left">Mã đơn</th>
    <th style="padding:12px;text-align:left">Khách hàng</th>
    <th style="padding:12px;text-align:left">Ngày đặt</th>
    <th style="padding:12px;text-align:left">Tổng tiền</th>
    <th style="padding:12px;text-align:left">Thanh toán</th>
    <th style="padding:12px;text-align:left">Trạng thái</th>
    <th style="padding:12px;text-align:left">Cập nhật trạng thái</th>
    <th style="padding:12px;text-align:left">Chi tiết</th>
  </tr>
  <c:forEach var="o" items="${orders}">
    <tr>
      <td style="padding:12px;border-bottom:1px solid #E5E7EB;vertical-align:top">#${o.id}</td>
      <td style="padding:12px;border-bottom:1px solid #E5E7EB;vertical-align:top">${o.name}<br><span style="color:#666;font-size:13px">${o.phone}</span></td>
      <td style="padding:12px;border-bottom:1px solid #E5E7EB;vertical-align:top"><fmt:formatDate value="${o.createdAt}" pattern="dd/MM/yyyy HH:mm"/></td>
      <td style="padding:12px;border-bottom:1px solid #E5E7EB;vertical-align:top"><fmt:formatNumber value="${o.total}" pattern="#,##0"/>đ</td>
      <td style="padding:12px;border-bottom:1px solid #E5E7EB;vertical-align:top">
        ${o.paymentMethod}
        <c:if test="${o.paymentMethod == 'QR' && o.status == 'Chờ xác nhận'}">
          <br><span style="color:#B45309;font-size:13px;font-weight:700">Chờ kiểm tra tiền CK</span>
        </c:if>
      </td>
      <td style="padding:12px;border-bottom:1px solid #E5E7EB;vertical-align:top">${o.status}</td>
      <td style="padding:12px;border-bottom:1px solid #E5E7EB;vertical-align:top">
        <c:choose>
          <c:when test="${o.status == 'Đã hủy'}">
            <span style="color:#666">—</span>
          </c:when>
          <c:when test="${o.status == 'Yêu cầu hoàn hàng' || o.status == 'Đã hoàn tiền'}">
            <span style="color:#666;font-size:13px">Xử lý ở mục Đổi trả/hoàn tiền</span>
          </c:when>
          <c:otherwise>
            <c:if test="${o.paymentMethod == 'QR' && o.status == 'Chờ xác nhận'}">
              <form action="${pageContext.request.contextPath}/admin/orders" method="post" style="margin-bottom:10px">
                <input type="hidden" name="orderId" value="${o.id}">
                <input type="hidden" name="status" value="Đã xác nhận">
                <button type="submit" style="background:#16A34A;color:#fff;border:0;padding:10px 16px;border-radius:999px;cursor:pointer;font-weight:700;width:100%">Đã nhận tiền, xác nhận đơn hàng</button>
                <p style="color:#666;font-size:12px;margin:6px 0 0">Kiểm tra tài khoản ngân hàng, thấy tiền vào rồi mới bấm.</p>
              </form>
            </c:if>
            <form action="${pageContext.request.contextPath}/admin/orders" method="post">
              <input type="hidden" name="orderId" value="${o.id}">
              <select name="status" style="padding:8px;border:1px solid #DCE8DE;border-radius:8px;margin-bottom:6px;width:100%;box-sizing:border-box">
                <option ${o.status == 'Chờ xác nhận' ? 'selected' : ''}>Chờ xác nhận</option>
                <option ${o.status == 'Đã xác nhận' ? 'selected' : ''}>Đã xác nhận</option>
                <option ${o.status == 'Đang giao' ? 'selected' : ''}>Đang giao</option>
                <option ${o.status == 'Đã giao' ? 'selected' : ''}>Đã giao</option>
                <option ${o.status == 'Đã hủy' ? 'selected' : ''}>Đã hủy</option>
              </select>
              <input type="text" name="reason" placeholder="Lý do (khi hủy đơn)" style="padding:8px;border:1px solid #DCE8DE;border-radius:8px;margin-bottom:6px;width:100%;box-sizing:border-box">
              <button type="submit" style="background:#2E4B3A;color:#fff;border:0;padding:8px 16px;border-radius:999px;cursor:pointer;font-weight:700">Cập nhật</button>
            </form>
          </c:otherwise>
        </c:choose>
      </td>
      <td style="padding:12px;border-bottom:1px solid #E5E7EB;vertical-align:top"><a href="${pageContext.request.contextPath}/order-detail?id=${o.id}" style="color:#2E4B3A;font-weight:700">Xem</a></td>
    </tr>
  </c:forEach>
</table>
<c:if test="${empty orders}">
  <p style="padding:12px;color:#666">Không có đơn hàng nào khớp bộ lọc.</p>
</c:if>
</div>
<jsp:include page="/admin/admin-footer.jsp"/>