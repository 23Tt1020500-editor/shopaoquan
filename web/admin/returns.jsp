<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<fmt:setLocale value="vi_VN"/>
<jsp:include page="/admin/admin-header.jsp"/>
<h1>Đổi trả/hoàn tiền</h1>
<c:if test="${param.done == '1'}">
  <p style="background:#DFF0E4;color:#2E4B3A;padding:10px 16px;border-radius:8px">Đã xử lý yêu cầu hoàn hàng.</p>
</c:if>
<c:if test="${empty returns}">
  <p>Chưa có yêu cầu hoàn hàng nào.</p>
</c:if>
<c:forEach var="o" items="${returns}">
  <div style="background:#fff;border-radius:16px;padding:20px;box-shadow:0 4px 16px rgba(0,0,0,.06);margin-bottom:16px">
    <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:8px">
      <div><b>Đơn #${o.id}</b> — ${o.name} (${o.phone}) · <fmt:formatDate value="${o.createdAt}" pattern="dd/MM/yyyy HH:mm"/> · Tổng: <fmt:formatNumber value="${o.total}" pattern="#,##0"/>đ · <a href="${pageContext.request.contextPath}/order-detail?id=${o.id}" style="color:#2E4B3A">Xem đơn</a></div>
      <span style="background:${o.status == 'Đã hoàn tiền' ? '#DFF0E4' : '#FEF3C7'};color:${o.status == 'Đã hoàn tiền' ? '#2E4B3A' : '#92400E'};padding:4px 12px;border-radius:999px;font-size:13px;font-weight:700">${o.status}</span>
    </div>
    <p>Lý do hoàn hàng: <b>${o.returnReason}</b></p>
    <p>Ngân hàng hoàn tiền: ${o.returnBank} - STK: ${o.returnAccount}</p>
    <c:if test="${not empty o.returnImage}">
      <p>Ảnh minh chứng:</p>
      <a href="${pageContext.request.contextPath}/assets/returns/${o.returnImage}" target="_blank"><img src="${pageContext.request.contextPath}/assets/returns/${o.returnImage}" style="max-width:220px;border-radius:12px"></a>
    </c:if>
    <c:if test="${not empty o.returnVideo}">
      <p>Video bóc hàng:</p>
      <video src="${pageContext.request.contextPath}/assets/returns/${o.returnVideo}" controls style="max-width:320px;border-radius:12px"></video>
    </c:if>
    <c:if test="${o.status == 'Yêu cầu hoàn hàng'}">
      <form action="${pageContext.request.contextPath}/admin/returns" method="post" style="margin-top:16px;border-top:1px solid #E5E7EB;padding-top:16px">
        <input type="hidden" name="orderId" value="${o.id}">
        <div style="display:grid;grid-template-columns:1fr 1fr;gap:12px">
          <div>
            <label style="display:block;font-size:13px;color:#666;margin-bottom:4px">Số tiền hoàn (đ)</label>
            <input type="number" name="refundAmount" value="${o.total}" min="0" style="width:100%;padding:10px;border:1px solid #DCE8DE;border-radius:10px;box-sizing:border-box">
          </div>
          <div>
            <label style="display:block;font-size:13px;color:#666;margin-bottom:4px">Ghi chú Admin</label>
            <input type="text" name="adminNote" placeholder="VD: Đã nhận hàng hoàn, đã chuyển tiền" style="width:100%;padding:10px;border:1px solid #DCE8DE;border-radius:10px;box-sizing:border-box">
          </div>
        </div>
        <div style="display:flex;gap:10px;margin-top:12px">
          <button type="submit" name="action" value="approve" style="background:#2E4B3A;color:#fff;border:0;padding:10px 22px;border-radius:999px;cursor:pointer;font-weight:700">Duyệt hoàn tiền</button>
          <button type="submit" name="action" value="reject" style="background:#fff;color:#B3261E;border:1px solid #B3261E;padding:10px 22px;border-radius:999px;cursor:pointer;font-weight:700">Từ chối</button>
        </div>
      </form>
    </c:if>
    <c:if test="${o.status == 'Đã hoàn tiền'}">
      <p style="margin-top:12px">Đã hoàn tiền: <b><fmt:formatNumber value="${o.refundAmount}" pattern="#,##0"/>đ</b></p>
      <c:if test="${not empty o.returnAdminNote}">
        <p>Ghi chú: ${o.returnAdminNote}</p>
      </c:if>
    </c:if>
  </div>
</c:forEach>
<jsp:include page="/admin/admin-footer.jsp"/>