<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<fmt:setLocale value="vi_VN"/>
<jsp:include page="/inc/header.jsp"/>
<jsp:include page="/inc/navbar.jsp"/>
<div style="max-width:900px;margin:24px auto;padding:0 16px">
  <h1>Thông báo của tôi</h1>
  <c:if test="${empty notifications}">
    <p>Bạn chưa có thông báo nào.</p>
  </c:if>
  <c:forEach var="n" items="${notifications}">
    <div style="background:${n.read ? '#fff' : '#E8F3EC'};border-radius:16px;padding:16px 20px;margin-bottom:12px;box-shadow:0 4px 16px rgba(0,0,0,.06)">
      <p style="margin:0 0 4px;font-weight:700">${n.title} <c:if test="${!n.read}"><span style="background:#2E4B3A;color:#fff;font-size:12px;padding:2px 8px;border-radius:999px">Mới</span></c:if></p>
      <p style="margin:0 0 4px;color:#333">${n.message}</p>
      <p style="margin:0;color:#888;font-size:13px"><fmt:formatDate value="${n.createdAt}" pattern="dd/MM/yyyy HH:mm"/></p>
      <c:if test="${not empty n.link}">
        <p style="margin:8px 0 0"><a href="${pageContext.request.contextPath}${n.link}" style="color:#2E4B3A;font-weight:700">Xem đơn →</a></p>
      </c:if>
    </div>
  </c:forEach>
</div>
<jsp:include page="/inc/footer.jsp"/>