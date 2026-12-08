<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<jsp:include page="/inc/header.jsp"/>
<jsp:include page="/inc/navbar.jsp"/>
<div style="padding:24px 16px;max-width:480px;margin:auto">
  <form action="${pageContext.request.contextPath}/register" method="post">
    <h3>Đăng ký</h3>
    <c:if test="${not empty error}"><p style="color:red">${error}</p></c:if>
    <label>Họ tên</label>
    <input name="name" placeholder="Họ tên" required>
    <label>Email</label>
    <input name="email" type="email" placeholder="Email" required>
    <label>Số điện thoại</label>
    <input name="phone" placeholder="Số điện thoại">
    <label>Mật khẩu</label>
    <input name="password" type="password" placeholder="Mật khẩu" required>
    <button class="btn-pink" type="submit">Đăng ký</button>
    <p>Đã có tài khoản? <a href="${pageContext.request.contextPath}/views/login.jsp">Đăng nhập</a></p>
  </form>
</div>
<jsp:include page="/inc/footer.jsp"/>