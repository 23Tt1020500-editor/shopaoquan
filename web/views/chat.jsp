<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<jsp:include page="/inc/header.jsp"/>
<jsp:include page="/inc/navbar.jsp"/>
<div style="max-width:760px;margin:24px auto;padding:0 16px">
  <a href="${pageContext.request.contextPath}/home" style="color:#2E4B3A;text-decoration:none;font-weight:700">← Về trang chủ</a>
  <div style="background:#fff;border-radius:24px;box-shadow:0 8px 30px rgba(0,0,0,.10);overflow:hidden;margin-top:12px">
    <div style="background:#2E4B3A;color:#fff;padding:14px 18px;display:flex;align-items:center;gap:12px">
      <div style="width:44px;height:44px;border-radius:50%;background:#fff;color:#2E4B3A;display:flex;align-items:center;justify-content:center;font-size:22px;font-weight:800">S</div>
      <div>
        <div style="font-weight:800;font-size:17px">Shop Áo Quần</div>
        <div style="font-size:13px;opacity:.85"><span style="display:inline-block;width:8px;height:8px;border-radius:50%;background:#7ED492;margin-right:4px"></span>Đang hoạt động · Trả lời nhanh</div>
      </div>
    </div>
    <div id="chat-list" style="background:#EAF0EB;padding:16px;height:420px;overflow-y:auto">
      <c:if test="${empty messages}">
        <div style="display:flex;justify-content:flex-start;margin:8px 0">
          <div style="background:#fff;border-radius:16px 16px 16px 4px;padding:10px 14px;max-width:75%;box-shadow:0 1px 4px rgba(0,0,0,.08)">
            <div style="font-size:12px;color:#2E4B3A;font-weight:700;margin-bottom:2px">Shop</div>
            Chào bạn, bạn cần tư vấn size, ship hay thanh toán ạ?
          </div>
        </div>
      </c:if>
      <c:forEach var="m" items="${messages}">
        <c:choose>
          <c:when test="${m[0] == 'Admin' || m[0] == 'AI'}">
            <div style="display:flex;justify-content:flex-start;margin:8px 0">
              <div style="background:#fff;border-radius:16px 16px 16px 4px;padding:10px 14px;max-width:75%;box-shadow:0 1px 4px rgba(0,0,0,.08)">
                <div style="font-size:12px;color:#2E4B3A;font-weight:700;margin-bottom:2px">Shop</div>
                <c:choose>
                  <c:when test="${m[0] == 'AI'}">${m[1]}</c:when>
                  <c:otherwise><c:out value="${m[1]}"/></c:otherwise>
                </c:choose>
                <c:if test="${not empty m[2]}">
                  <c:choose>
                    <c:when test="${m[3] == 'image'}"><br><img src="${pageContext.request.contextPath}/assets/chat/${m[2]}" style="max-width:100%;border-radius:12px;margin-top:6px"></c:when>
                    <c:otherwise><br><video src="${pageContext.request.contextPath}/assets/chat/${m[2]}" controls style="max-width:100%;border-radius:12px;margin-top:6px"></video></c:otherwise>
                  </c:choose>
                </c:if>
              </div>
            </div>
          </c:when>
          <c:otherwise>
            <div style="display:flex;justify-content:flex-end;margin:8px 0">
              <div style="background:#2E4B3A;color:#fff;border-radius:16px 16px 4px 16px;padding:10px 14px;max-width:75%">
                <c:out value="${m[1]}"/>
                <c:if test="${not empty m[2]}">
                  <c:choose>
                    <c:when test="${m[3] == 'image'}"><br><img src="${pageContext.request.contextPath}/assets/chat/${m[2]}" style="max-width:100%;border-radius:12px;margin-top:6px"></c:when>
                    <c:otherwise><br><video src="${pageContext.request.contextPath}/assets/chat/${m[2]}" controls style="max-width:100%;border-radius:12px;margin-top:6px"></video></c:otherwise>
                  </c:choose>
                </c:if>
              </div>
            </div>
          </c:otherwise>
        </c:choose>
      </c:forEach>
    </div>
    <form action="${pageContext.request.contextPath}/chat" method="post" enctype="multipart/form-data" accept-charset="UTF-8" style="padding:14px 16px;border-top:1px solid #DCE8DE">
      <div style="display:flex;gap:8px;align-items:center;flex-wrap:wrap">
        <label for="chat-file" style="background:#EAF0EB;color:#2E4B3A;border:0;padding:10px 14px;border-radius:999px;cursor:pointer;font-weight:700;font-size:14px">+ Hình / Video</label>
        <input type="file" id="chat-file" name="chatFile" accept="image/*,video/*" style="display:none">
        <input name="message" type="text" placeholder="Nhắn cho shop..." style="flex:1;min-width:180px;padding:12px;border:1px solid #DCE8DE;border-radius:999px;outline:none">
        <button type="submit" style="background:#2E4B3A;color:#fff;border:0;padding:12px 24px;border-radius:999px;cursor:pointer;font-weight:700">Gửi</button>
      </div>
      <div style="margin-top:6px;font-size:13px;color:#666"><span id="chat-file-name"></span></div>
    </form>
  </div>
  <p style="color:#666;font-size:13px;margin-top:12px">Bạn có thể gửi kèm hình ảnh hoặc video. Shop sẽ trả lời trong khung chat này.</p>
</div>
<jsp:include page="/inc/footer.jsp"/>
<script>
  let fi = document.getElementById("chat-file");
  if(fi) fi.addEventListener("change", function(){
    let label = document.getElementById("chat-file-name");
    if(label) label.textContent = fi.files.length > 0 ? "Đã chọn: " + fi.files[0].name : "";
  });
  let list = document.getElementById("chat-list");
  if(list) list.scrollTop = list.scrollHeight;
</script>