<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<div style="max-width:480px;margin:40px auto;background:#fff;padding:32px;border-radius:20px">
  <h2>Đăng nhập</h2>
  <c:if test="${param.reset == '1'}"><p style="background:#EAF0EB;color:#2E4B3A;padding:12px 16px;border-radius:12px">Đã đổi mật khẩu, đăng nhập lại nhé.</p></c:if>
  <c:if test="${not empty error}"><p style="color:#C0392B">${error}</p></c:if>
  <form action="${pageContext.request.contextPath}/login" method="post">
    <label>Email</label>
    <input type="email" name="email" placeholder="Email của bạn" required style="width:100%">
    <label>Mật khẩu</label>
    <input type="password" name="password" placeholder="Mật khẩu" required style="width:100%">
    <label><input type="checkbox" name="remember" value="1"> Ghi nhớ đăng nhập</label>
    <button class="btn-pink" type="submit" style="width:100%;margin-top:16px">Đăng nhập</button>
  </form>
  <p style="margin-top:12px;text-align:right"><a href="${pageContext.request.contextPath}/forgot-password">Quên mật khẩu?</a></p>
  <p>Chưa có tài khoản? <a href="${pageContext.request.contextPath}/register">Đăng ký</a></p>
</div>