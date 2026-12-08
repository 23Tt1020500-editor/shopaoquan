<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<fmt:setLocale value="vi_VN"/>
<jsp:include page="/admin/admin-header.jsp"/>
<h1>Quản lý giao hàng</h1>
<c:if test="${param.done == '1'}">
  <p style="background:#DFF0E4;color:#2E4B3A;padding:10px 16px;border-radius:8px">Đã lưu vận đơn.</p>
</c:if>
<div style="background:#fff;border-radius:16px;padding:16px;box-shadow:0 4px 16px rgba(0,0,0,.06);overflow-x:auto">
<table style="width:100%;border-collapse:collapse;table-layout:fixed">
  <colgroup>
    <col style="width:70px">
    <col style="width:170px">
    <col style="width:200px">
    <col style="width:110px">
    <col style="width:110px">
    <col>
  </colgroup>
  <tr style="background:#2E4B3A;color:#fff">
    <th style="padding:12px;text-align:left">Mã đơn</th>
    <th style="padding:12px;text-align:left">Khách hàng</th>
    <th style="padding:12px;text-align:left">Địa chỉ</th>
    <th style="padding:12px;text-align:left">Tổng tiền</th>
    <th style="padding:12px;text-align:left">Trạng thái đơn</th>
    <th style="padding:12px;text-align:left">Cập nhật vận chuyển</th>
  </tr>
  <c:forEach var="s" items="${shipments}">
    <tr>
      <td style="padding:12px;border-bottom:1px solid #E5E7EB;vertical-align:top"><a href="${pageContext.request.contextPath}/order-detail?id=${s.orderId}" style="color:#2E4B3A;font-weight:700;text-decoration:none">#${s.orderId}</a></td>
      <td style="padding:12px;border-bottom:1px solid #E5E7EB;vertical-align:top">${s.customerName}<br><span style="color:#666;font-size:13px">${s.phone}</span></td>
      <td style="padding:12px;border-bottom:1px solid #E5E7EB;vertical-align:top">${s.address}</td>
      <td style="padding:12px;border-bottom:1px solid #E5E7EB;vertical-align:top"><fmt:formatNumber value="${s.total}" pattern="#,##0"/>đ</td>
      <td style="padding:12px;border-bottom:1px solid #E5E7EB;vertical-align:top">${s.orderStatus}</td>
      <td style="padding:12px;border-bottom:1px solid #E5E7EB;vertical-align:top">
        <form action="${pageContext.request.contextPath}/admin/shipments" method="post" enctype="multipart/form-data" style="display:grid;grid-template-columns:1fr 1fr;gap:8px">
          <input type="hidden" name="orderId" value="${s.orderId}">
          <div>
            <label style="display:block;font-size:12px;color:#666;margin-bottom:4px">Đơn vị vận chuyển</label>
            <select name="carrier" style="width:100%;padding:8px;border:1px solid #DCE8DE;border-radius:8px;box-sizing:border-box">
              <option value="">-- Chọn --</option>
              <c:forEach var="c" items="${carriers}">
                <option value="${c}" ${s.carrier == c ? 'selected' : ''}>${c}</option>
              </c:forEach>
            </select>
          </div>
          <div>
            <label style="display:block;font-size:12px;color:#666;margin-bottom:4px">Mã vận đơn</label>
            <input type="text" name="trackingCode" value="${s.trackingCode}" placeholder="Mã vận đơn" style="width:100%;padding:8px;border:1px solid #DCE8DE;border-radius:8px;box-sizing:border-box">
          </div>
          <div>
            <label style="display:block;font-size:12px;color:#666;margin-bottom:4px">Trạng thái giao</label>
            <select name="status" style="width:100%;padding:8px;border:1px solid #DCE8DE;border-radius:8px;box-sizing:border-box">
              <option ${empty s.status || s.status == 'Chờ lấy hàng' ? 'selected' : ''}>Chờ lấy hàng</option>
              <option ${s.status == 'Đang giao' ? 'selected' : ''}>Đang giao</option>
              <option ${s.status == 'Đã giao' ? 'selected' : ''}>Đã giao</option>
              <option ${s.status == 'Giao thất bại' ? 'selected' : ''}>Giao thất bại</option>
            </select>
          </div>
          <div>
            <label style="display:block;font-size:12px;color:#666;margin-bottom:4px">Lý do giao thất bại</label>
            <input type="text" name="failReason" value="${s.failReason}" placeholder="Lý do (nếu giao thất bại)" style="width:100%;padding:8px;border:1px solid #DCE8DE;border-radius:8px;box-sizing:border-box">
          </div>
          <div style="grid-column:1 / -1">
            <label style="display:block;font-size:12px;color:#666;margin-bottom:4px">Ảnh minh chứng</label>
            <c:if test="${not empty s.proofImage}">
              <a href="${pageContext.request.contextPath}/assets/shipments/${s.proofImage}" target="_blank"><img src="${pageContext.request.contextPath}/assets/shipments/${s.proofImage}" style="width:60px;height:60px;object-fit:cover;border-radius:8px;display:block;margin-bottom:6px"></a>
            </c:if>
            <input type="file" name="proofImage" accept="image/*" style="width:100%">
          </div>
          <button type="submit" style="grid-column:1 / -1;background:#2E4B3A;color:#fff;border:0;padding:10px;border-radius:999px;cursor:pointer;font-weight:700">Lưu</button>
        </form>
      </td>
    </tr>
  </c:forEach>
</table>
</div>
<jsp:include page="/admin/admin-footer.jsp"/>