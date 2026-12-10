<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<jsp:include page="/inc/header.jsp"/>
<jsp:include page="/inc/navbar.jsp"/>
<div style="max-width:520px;margin:32px auto;padding:0 16px">
  <h1>Quên mật khẩu</h1>
  <c:if test="${param.err == 'notfound'}">
    <p style="background:#FDECEA;color:#C62828;padding:12px 16px;border-radius:12px">Email này chưa đăng ký tài khoản.</p>
  </c:if>
  <c:if test="${err == 'passmismatch'}">
    <p style="background:#FDECEA;color:#C62828;padding:12px 16px;border-radius:12px">Mật khẩu mới nhập lại không khớp hoặc còn trống.</p>
  </c:if>

  <c:choose>
    <c:when test="${not empty resetEmail}">
      <p>Đặt mật khẩu mới cho tài khoản <b>${resetEmail}</b>.</p>
      <form action="${pageContext.request.contextPath}/forgot-password" method="post" style="background:#fff;border:1px solid #e5e5e5;border-radius:16px;padding:24px;display:flex;flex-direction:column;gap:16px">
        <input type="hidden" name="action" value="reset">
        <input type="hidden" name="email" value="${resetEmail}">
        <div>
          <label>Mật khẩu mới</label>
          <input type="password" name="newPass" required style="width:100%;padding:10px 12px;border:1px solid #ccc;border-radius:10px">
        </div>
        <div>
          <label>Nhập lại mật khẩu mới</label>
          <input type="password" name="confirmPass" required style="width:100%;padding:10px 12px;border:1px solid #ccc;border-radius:10px">
        </div>
        <button class="btn-pink" type="submit">Đặt lại mật khẩu</button>
      </form>
    </c:when>
    <c:otherwise>
      <p>Nhập email bạn đã dùng để đăng ký, mình sẽ cho bạn đặt lại mật khẩu mới.</p>
      <form action="${pageContext.request.contextPath}/forgot-password" method="post" style="background:#fff;border:1px solid #e5e5e5;border-radius:16px;padding:24px;display:flex;flex-direction:column;gap:16px">
        <input type="hidden" name="action" value="verify">
        <div>
          <label>Email</label>
          <input type="email" name="email" required placeholder="vidu@gmail.com" style="width:100%;padding:10px 12px;border:1px solid #ccc;border-radius:10px">
        </div>
        <button class="btn-pink" type="submit">Tiếp tục</button>
      </form>
    </c:otherwise>
  </c:choose>
  <p style="margin-top:16px"><a href="${pageContext.request.contextPath}/login">Quay lại đăng nhập</a></p>
</div>
<jsp:include page="/inc/footer.jsp"/>