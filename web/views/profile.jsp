<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<fmt:setLocale value="vi_VN"/>
<jsp:include page="/inc/header.jsp"/>
<jsp:include page="/inc/navbar.jsp"/>
<div style="max-width:640px;margin:32px auto;padding:0 16px">
  <h1>Hồ sơ của tôi</h1>
  <c:if test="${param.done == '1'}">
    <p style="background:#EAF0EB;color:#2E4B3A;padding:12px 16px;border-radius:12px">Đã lưu hồ sơ.</p>
  </c:if>
  <c:if test="${param.done == 'addr'}">
    <p style="background:#EAF0EB;color:#2E4B3A;padding:12px 16px;border-radius:12px">Đã lưu địa chỉ giao hàng.</p>
  </c:if>
  <c:if test="${param.done == 'pass'}">
    <p style="background:#EAF0EB;color:#2E4B3A;padding:12px 16px;border-radius:12px">Đã đổi mật khẩu.</p>
  </c:if>
  <c:if test="${param.err == 'empty'}">
    <p style="background:#FDECEA;color:#C62828;padding:12px 16px;border-radius:12px">Vui lòng nhập tên.</p>
  </c:if>
  <c:if test="${param.err == 'addrempty'}">
    <p style="background:#FDECEA;color:#C62828;padding:12px 16px;border-radius:12px">Vui lòng nhập địa chỉ.</p>
  </c:if>
  <c:if test="${param.err == 'wrongpass'}">
    <p style="background:#FDECEA;color:#C62828;padding:12px 16px;border-radius:12px">Mật khẩu hiện tại không đúng.</p>
  </c:if>
  <c:if test="${param.err == 'passmismatch'}">
    <p style="background:#FDECEA;color:#C62828;padding:12px 16px;border-radius:12px">Mật khẩu mới nhập lại không khớp hoặc còn trống.</p>
  </c:if>

  <div style="display:flex;gap:12px;margin-bottom:20px">
    <div style="flex:1;background:#fff;border:1px solid #e5e5e5;border-radius:16px;padding:16px;text-align:center">
      <div style="font-size:24px;font-weight:800;color:#2E4B3A">${orderCount}</div>
      <div>Đơn đã giao</div>
    </div>
    <div style="flex:1;background:#fff;border:1px solid #e5e5e5;border-radius:16px;padding:16px;text-align:center">
      <div style="font-size:24px;font-weight:800;color:#2E4B3A"><fmt:formatNumber value="${orderTotal}" pattern="#,##0"/>đ</div>
      <div>Tổng tiền đã mua</div>
    </div>
  </div>

  <h2>Thông tin cá nhân</h2>
  <form action="${pageContext.request.contextPath}/profile" method="post" style="background:#fff;border:1px solid #e5e5e5;border-radius:16px;padding:24px;display:flex;flex-direction:column;gap:16px;margin-bottom:24px">
    <input type="hidden" name="action" value="profile">
    <div>
      <label>Họ tên</label>
      <input type="text" name="name" value="${profileName}" required style="width:100%;padding:10px 12px;border:1px solid #ccc;border-radius:10px">
    </div>
    <div>
      <label>Email</label>
      <input type="email" value="${profileEmail}" disabled style="width:100%;padding:10px 12px;border:1px solid #ccc;border-radius:10px;background:#f5f5f5">
      <p style="margin:6px 0 0;font-size:13px;color:#666">Email dùng để đăng nhập nên không đổi được.</p>
    </div>
    <div>
      <label>Số điện thoại</label>
      <input type="text" name="phone" value="${profilePhone}" style="width:100%;padding:10px 12px;border:1px solid #ccc;border-radius:10px">
    </div>
    <div>
      <label>Vai trò</label>
      <input type="text" value="${profileRole}" disabled style="width:100%;padding:10px 12px;border:1px solid #ccc;border-radius:10px;background:#f5f5f5">
    </div>
    <button class="btn-pink" type="submit">Lưu thay đổi</button>
  </form>

  <h2>Địa chỉ giao hàng mặc định</h2>
  <form action="${pageContext.request.contextPath}/profile" method="post" style="background:#fff;border:1px solid #e5e5e5;border-radius:16px;padding:24px;display:flex;flex-direction:column;gap:16px;margin-bottom:24px">
    <input type="hidden" name="action" value="address">
    <input type="hidden" name="addrId" value="${addrId}">
    <div>
      <label>Tên người nhận</label>
      <input type="text" name="addrName" value="${addrName}" style="width:100%;padding:10px 12px;border:1px solid #ccc;border-radius:10px">
    </div>
    <div>
      <label>Số điện thoại</label>
      <input type="text" name="addrPhone" value="${addrPhone}" style="width:100%;padding:10px 12px;border:1px solid #ccc;border-radius:10px">
    </div>
    <div>
      <label>Địa chỉ</label>
      <textarea name="addrText" rows="3" style="width:100%;padding:10px 12px;border:1px solid #ccc;border-radius:10px">${addrText}</textarea>
    </div>
    <button class="btn-pink" type="submit">Lưu địa chỉ</button>
  </form>

  <h2>Đổi mật khẩu</h2>
  <form action="${pageContext.request.contextPath}/profile" method="post" style="background:#fff;border:1px solid #e5e5e5;border-radius:16px;padding:24px;display:flex;flex-direction:column;gap:16px;margin-bottom:24px">
    <input type="hidden" name="action" value="password">
    <div>
      <label>Mật khẩu hiện tại</label>
      <input type="password" name="currentPass" required style="width:100%;padding:10px 12px;border:1px solid #ccc;border-radius:10px">
    </div>
    <div>
      <label>Mật khẩu mới</label>
      <input type="password" name="newPass" required style="width:100%;padding:10px 12px;border:1px solid #ccc;border-radius:10px">
    </div>
    <div>
      <label>Nhập lại mật khẩu mới</label>
      <input type="password" name="confirmPass" required style="width:100%;padding:10px 12px;border:1px solid #ccc;border-radius:10px">
    </div>
    <button class="btn-pink" type="submit">Đổi mật khẩu</button>
  </form>

  <p style="margin-top:16px">
    <a href="${pageContext.request.contextPath}/my-orders">Đơn hàng của tôi</a> |
    <a href="${pageContext.request.contextPath}/views/favorites.jsp">SP yêu thích</a>
  </p>
</div>
<jsp:include page="/inc/footer.jsp"/>