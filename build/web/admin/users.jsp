<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<jsp:include page="/admin/admin-header.jsp"/>
<h1>Quản lý người dùng</h1>
<c:if test="${param.done == 'locked'}">
  <div id="toast" style="background:#C0392B;color:#fff;padding:12px 20px;border-radius:12px;margin:16px 0">Đã khóa tài khoản</div>
  <script>setTimeout(function(){ document.getElementById("toast").style.display = "none"; }, 3000);</script>
</c:if>
<c:if test="${param.done == 'unlocked'}">
  <div id="toast" style="background:#2E4B3A;color:#fff;padding:12px 20px;border-radius:12px;margin:16px 0">Đã mở tài khoản</div>
  <script>setTimeout(function(){ document.getElementById("toast").style.display = "none"; }, 3000);</script>
</c:if>
<c:if test="${param.done == '1'}">
  <div id="toast" style="background:#2E4B3A;color:#fff;padding:12px 20px;border-radius:12px;margin:16px 0">Đã xác nhận thành công</div>
  <script>setTimeout(function(){ document.getElementById("toast").style.display = "none"; }, 3000);</script>
</c:if>
<p><i>Mật khẩu không bao giờ hiện ở trang Admin.</i></p>
<form action="${pageContext.request.contextPath}/admin/users" method="get">
  <input name="q" value="${param.q}" placeholder="Tìm theo tên hoặc email...">
  <button class="btn-dark" type="submit">Tìm</button>
</form>
<table class="admin-table">
  <tr><th>ID</th><th>Tên</th><th>Email</th><th>SĐT</th><th>Vai trò</th><th>Trạng thái</th><th></th></tr>
  <c:forEach var="u" items="${users}">
    <tr>
      <td>${u.id}</td>
      <td>${u.name}</td>
      <td>${u.email}</td>
      <td>${u.phone}</td>
      <td>${u.role}</td>
      <td>${u.status}</td>
      <td style="white-space:nowrap">
        <form action="${pageContext.request.contextPath}/admin/users" method="get" style="display:inline">
          <input type="hidden" name="action" value="setrole">
          <input type="hidden" name="id" value="${u.id}">
          <select name="role">
            <option value="Khach" ${u.role == 'Khach' ? 'selected' : ''}>Khách</option>
            <option value="Admin" ${u.role == 'Admin' ? 'selected' : ''}>Admin</option>
          </select>
          <button class="btn-dark" type="submit">Xác nhận</button>
        </form>
        | <a href="${pageContext.request.contextPath}/admin/users?action=lock&id=${u.id}">Khóa/Mở</a>
        | <a href="${pageContext.request.contextPath}/admin/users?action=delete&id=${u.id}">Xóa</a>
      </td>
    </tr>
  </c:forEach>
</table>
<jsp:include page="/admin/admin-footer.jsp"/>