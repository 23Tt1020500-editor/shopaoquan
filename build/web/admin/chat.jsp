<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<jsp:include page="/admin/admin-header.jsp"/>
<h1>Chat với khách</h1>
<div style="background:#fff;border-radius:16px;box-shadow:0 4px 16px rgba(0,0,0,.06);display:flex;overflow:hidden;min-height:560px">
  <div style="width:280px;flex-shrink:0;border-right:1px solid #E5E7EB;overflow:auto">
    <p style="padding:16px 16px 8px;margin:0;font-weight:700;color:#666">Khách hàng</p>
    <c:forEach var="c" items="${customers}">
      <a href="${pageContext.request.contextPath}/admin/chat?userId=${c.id}" style="display:block;padding:12px 16px;text-decoration:none;color:#111;background:${c.id == selectedUserId ? '#E8F3EC' : '#fff'};border-bottom:1px solid #F1F5F9">
        ${c.name}
        <c:if test="${c.unread > 0}"><span style="background:#E5484D;color:#fff;border-radius:999px;padding:1px 8px;font-size:12px;margin-left:6px">${c.unread}</span></c:if>
      </a>
    </c:forEach>
    <c:if test="${empty customers}">
      <p style="padding:16px;color:#666">Chưa có khách nào nhắn tin.</p>
    </c:if>
  </div>
  <div style="flex:1;display:flex;flex-direction:column;min-width:0">
    <c:choose>
      <c:when test="${selectedUserId == null}">
        <p style="padding:24px;color:#666">Chọn một khách hàng để xem tin nhắn.</p>
      </c:when>
      <c:otherwise>
        <div style="padding:14px 20px;border-bottom:1px solid #E5E7EB;background:#2E4B3A;color:#fff">
          <b>${selectedName}</b> <span style="font-size:13px;opacity:.8">· Khách hàng</span>
          <div style="font-size:12px;opacity:.85;margin-top:2px">Trợ lý AI đang trả lời thay bạn những câu đơn giản — bạn vẫn có thể nhắn tiếp bất cứ lúc nào.</div>
        </div>
        <div style="flex:1;padding:20px;background:#EAF0EB;overflow:auto">
          <c:forEach var="m" items="${messages}">
            <c:choose>
              <c:when test="${m.sender == 'AI'}">
                <div style="display:flex;justify-content:flex-end;margin-bottom:12px">
                  <div style="max-width:70%;padding:10px 14px;border-radius:16px;background:#EDE9FE;color:#111;box-shadow:0 2px 6px rgba(0,0,0,.08);border:1px solid #C7D2FE">
                    <div style="font-size:12px;font-weight:700;color:#6D28D9;margin-bottom:4px">Trợ lý AI — trả lời thay bạn</div>
                    <c:if test="${not empty m.message}">
                      <div>${m.message}</div>
                    </c:if>
                    <c:if test="${not empty m.productName}">
                      <div style="font-size:12px;opacity:.75;margin-top:4px">[SP: ${m.productName}]</div>
                    </c:if>
                    <c:if test="${not empty m.attachment}">
                      <c:choose>
                        <c:when test="${m.attachmentType == 'video'}">
                          <video src="${pageContext.request.contextPath}/assets/chat/${m.attachment}" controls style="max-width:100%;border-radius:12px;margin-top:6px"></video>
                        </c:when>
                        <c:otherwise>
                          <img src="${pageContext.request.contextPath}/assets/chat/${m.attachment}" style="max-width:100%;border-radius:12px;margin-top:6px">
                        </c:otherwise>
                      </c:choose>
                    </c:if>
                    <div style="font-size:11px;opacity:.7;margin-top:4px"><fmt:formatDate value="${m.createdAt}" pattern="dd/MM/yyyy HH:mm"/></div>
                  </div>
                </div>
              </c:when>
              <c:otherwise>
                <div style="display:flex;justify-content:${m.sender == 'Admin' ? 'flex-end' : 'flex-start'};margin-bottom:12px">
                  <div style="max-width:70%;padding:10px 14px;border-radius:16px;background:${m.sender == 'Admin' ? '#2E4B3A' : '#fff'};color:${m.sender == 'Admin' ? '#fff' : '#111'};box-shadow:0 2px 6px rgba(0,0,0,.08)">
                    <c:if test="${m.sender == 'Admin'}">
                      <div style="font-size:12px;font-weight:700;opacity:.85;margin-bottom:4px">Bạn</div>
                    </c:if>
                    <c:if test="${m.sender == 'Khach'}">
                      <div style="font-size:12px;font-weight:700;opacity:.7;margin-bottom:4px">${selectedName}</div>
                    </c:if>
                    <c:if test="${not empty m.message}">
                      <div>${m.message}</div>
                    </c:if>
                    <c:if test="${not empty m.productName}">
                      <div style="font-size:12px;opacity:.75;margin-top:4px">[SP: ${m.productName}]</div>
                    </c:if>
                    <c:if test="${not empty m.attachment}">
                      <c:choose>
                        <c:when test="${m.attachmentType == 'video'}">
                          <video src="${pageContext.request.contextPath}/assets/chat/${m.attachment}" controls style="max-width:100%;border-radius:12px;margin-top:6px"></video>
                        </c:when>
                        <c:otherwise>
                          <img src="${pageContext.request.contextPath}/assets/chat/${m.attachment}" style="max-width:100%;border-radius:12px;margin-top:6px">
                        </c:otherwise>
                      </c:choose>
                    </c:if>
                    <div style="font-size:11px;opacity:.7;margin-top:4px"><fmt:formatDate value="${m.createdAt}" pattern="dd/MM/yyyy HH:mm"/></div>
                  </div>
                </div>
              </c:otherwise>
            </c:choose>
          </c:forEach>
          <c:if test="${empty messages}">
            <p style="color:#666;text-align:center">Chưa có tin nhắn nào.</p>
          </c:if>
        </div>
        <form action="${pageContext.request.contextPath}/admin/chat" method="post" enctype="multipart/form-data" style="display:flex;gap:8px;padding:12px 16px;border-top:1px solid #E5E7EB;align-items:center;flex-wrap:wrap">
          <input type="hidden" name="userId" value="${selectedUserId}">
          <input type="text" name="message" placeholder="Nhập tin nhắn..." style="flex:1;padding:10px 14px;border:1px solid #DCE8DE;border-radius:999px;min-width:160px">
          <label style="background:#EAF0EB;color:#2E4B3A;padding:10px 14px;border-radius:999px;cursor:pointer;font-weight:700;white-space:nowrap">+ Hình / Video
            <input type="file" name="chatFile" accept="image/*,video/*" style="display:none" onchange="document.getElementById('adminFileName').textContent = this.files[0] ? this.files[0].name : ''">
          </label>
          <span id="adminFileName" style="font-size:13px;color:#666;max-width:140px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap"></span>
          <button type="submit" style="background:#2E4B3A;color:#fff;border:0;padding:10px 22px;border-radius:999px;cursor:pointer;font-weight:700">Gửi</button>
        </form>
      </c:otherwise>
    </c:choose>
  </div>
</div>
<jsp:include page="/admin/admin-footer.jsp"/>