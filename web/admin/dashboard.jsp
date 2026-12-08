<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<fmt:setLocale value="vi_VN"/>
<jsp:include page="/admin/admin-header.jsp"/>
<h1>Tổng quan</h1>
<div style="display:flex;gap:16px;flex-wrap:wrap;margin-bottom:16px">
  <div style="flex:1;min-width:180px;background:#fff;border-radius:16px;padding:20px;box-shadow:0 4px 16px rgba(0,0,0,.06)">
    <p style="margin:0;color:#666">Doanh thu (đơn đã giao)</p>
    <p style="margin:8px 0 0;font-size:26px;font-weight:800;color:#2E4B3A"><fmt:formatNumber value="${totalRevenue}" pattern="#,##0"/>đ</p>
  </div>
  <div style="flex:1;min-width:180px;background:#fff;border-radius:16px;padding:20px;box-shadow:0 4px 16px rgba(0,0,0,.06)">
    <p style="margin:0;color:#666">Tổng đơn hàng</p>
    <p style="margin:8px 0 0;font-size:26px;font-weight:800;color:#2E4B3A">${orderCount}</p>
  </div>
  <div style="flex:1;min-width:180px;background:#fff;border-radius:16px;padding:20px;box-shadow:0 4px 16px rgba(0,0,0,.06)">
    <p style="margin:0;color:#666">Sản phẩm</p>
    <p style="margin:8px 0 0;font-size:26px;font-weight:800;color:#2E4B3A">${productCount}</p>
  </div>
  <div style="flex:1;min-width:180px;background:#fff;border-radius:16px;padding:20px;box-shadow:0 4px 16px rgba(0,0,0,.06)">
    <p style="margin:0;color:#666">Người dùng</p>
    <p style="margin:8px 0 0;font-size:26px;font-weight:800;color:#2E4B3A">${userCount}</p>
  </div>
</div>
<div style="display:flex;gap:16px;flex-wrap:wrap;margin-bottom:16px">
  <a href="${pageContext.request.contextPath}/admin/orders?status=Chờ xác nhận" style="flex:1;min-width:180px;background:#FFF7E6;border:1px solid #F5D9A0;border-radius:16px;padding:16px 20px;text-decoration:none;color:#111">
    <span style="color:#666">Chờ xác nhận</span><br><b style="font-size:22px;color:#B7791F">${pendingCount} đơn</b>
  </a>
  <a href="${pageContext.request.contextPath}/admin/orders?status=Đang giao" style="flex:1;min-width:180px;background:#E8F1FF;border:1px solid #B9D2F2;border-radius:16px;padding:16px 20px;text-decoration:none;color:#111">
    <span style="color:#666">Đang giao</span><br><b style="font-size:22px;color:#2563EB">${shippingCount} đơn</b>
  </a>
  <a href="${pageContext.request.contextPath}/admin/returns" style="flex:1;min-width:180px;background:#FDECEC;border:1px solid #F5B8B8;border-radius:16px;padding:16px 20px;text-decoration:none;color:#111">
    <span style="color:#666">Yêu cầu hoàn hàng</span><br><b style="font-size:22px;color:#B3261E">${returnCount} đơn</b>
  </a>
</div>
<div style="background:#fff;border-radius:16px;padding:16px;box-shadow:0 4px 16px rgba(0,0,0,.06);overflow-x:auto">
  <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:12px">
    <h2 style="margin:0">Đơn hàng mới nhất</h2>
    <a href="${pageContext.request.contextPath}/admin/orders" style="color:#2E4B3A;font-weight:700">Xem tất cả →</a>
  </div>
  <table style="width:100%;border-collapse:collapse">
    <tr style="background:#2E4B3A;color:#fff">
      <th style="padding:12px;text-align:left">Mã đơn</th>
      <th style="padding:12px;text-align:left">Khách hàng</th>
      <th style="padding:12px;text-align:left">Tổng tiền</th>
      <th style="padding:12px;text-align:left">Trạng thái</th>
      <th style="padding:12px;text-align:left">Thao tác</th>
    </tr>
    <c:forEach var="o" items="${recentOrders}">
      <tr>
        <td style="padding:12px;border-bottom:1px solid #E5E7EB">#${o.id}</td>
        <td style="padding:12px;border-bottom:1px solid #E5E7EB">${o.name}</td>
        <td style="padding:12px;border-bottom:1px solid #E5E7EB"><fmt:formatNumber value="${o.total}" pattern="#,##0"/>đ</td>
        <td style="padding:12px;border-bottom:1px solid #E5E7EB">${o.status}</td>
        <td style="padding:12px;border-bottom:1px solid #E5E7EB"><a href="${pageContext.request.contextPath}/order-detail?id=${o.id}" style="color:#2E4B3A;font-weight:700">Xem chi tiết</a></td>
      </tr>
    </c:forEach>
  </table>
</div>
<jsp:include page="/admin/admin-footer.jsp"/>