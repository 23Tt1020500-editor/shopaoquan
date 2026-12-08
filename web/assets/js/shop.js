function favKey(){
  return "favorites_" + (window.currentUserId || "guest");
}
function searchProducts(){
  let q = document.getElementById("search-input").value.toLowerCase();
  document.querySelectorAll(".product-card").forEach(function(card){
    let name = card.querySelector("h3").innerText.toLowerCase();
    card.style.display = name.includes(q) ? "" : "none";
  });
}
function filterCategory(id){
  document.querySelectorAll(".product-card").forEach(function(card){
    card.style.display = (id === 0 || card.getAttribute("data-category") == id) ? "" : "none";
  });
}
function showFavToast(msg){
  let old = document.getElementById("fav-toast");
  if(old) old.remove();
  let t = document.createElement("div");
  t.id = "fav-toast";
  t.textContent = msg;
  t.style.cssText = "position:fixed;bottom:24px;left:50%;transform:translateX(-50%);background:#2E4B3A;color:#fff;padding:10px 18px;border-radius:20px;z-index:9999;font-size:14px";
  document.body.appendChild(t);
  setTimeout(function(){ t.remove(); }, 2000);
}
function toggleFavorite(id, name, price, image){
  let btn = null;
  if(name && typeof name === "object" && name.closest){
    btn = name;
    let card = btn.closest(".product-card");
    if(card){
      let h3 = card.querySelector("h3");
      let priceEl = card.querySelector(".price");
      let imgEl = card.querySelector("img");
      name = h3 ? h3.innerText.trim() : "";
      price = priceEl ? parseInt(priceEl.innerText.replace(/[^0-9]/g, ""), 10) || 0 : 0;
      image = imgEl ? imgEl.getAttribute("src") : "";
    }
  }
  let favs = JSON.parse(localStorage.getItem(favKey()) || "[]");
  let idx = favs.findIndex(function(f){ return (f.id || f) == id; });
  let added = idx < 0;
  if(idx >= 0){
    favs.splice(idx, 1);
  } else {
    favs.push({id: id, name: name, price: price, image: image});
  }
  localStorage.setItem(favKey(), JSON.stringify(favs));
  if(btn) btn.textContent = added ? "Đã yêu thích" : "Yêu thích";
  showFavToast(added ? "Đã thêm vào SP yêu thích" : "Đã bỏ yêu thích");
}
function chatFileHtml(text){
  return text.replace(/\]+)\]/g, function(m, type, file){
    if(type === "image") return '<br><img src="/shopaoquan/assets/chat/' + file + '" style="max-width:100%;border-radius:12px;margin-top:6px">';
    return '<br><video src="/shopaoquan/assets/chat/' + file + '" controls style="max-width:100%;border-radius:12px;margin-top:6px"></video>';
  });
}
function loadChatHistory(){
  let box = document.getElementById("chat-box");
  if(!box) return;
  fetch("/shopaoquan/chat?t=" + Date.now())
    .then(function(r){ return r.text(); })
    .then(function(text){
      if(!text.trim()) return;
      let html = "";
      text.trim().split("\n").forEach(function(line){
        let cut = line.indexOf(": ");
        if(cut < 0) return;
        let sender = line.substring(0, cut);
        let msg = line.substring(cut + 2);
        let who = sender === "Admin" ? "Shop" : "Bạn";
        html += "<p><b>" + who + ":</b> " + chatFileHtml(msg) + "</p>";
      });
      box.innerHTML = html;
      box.scrollTop = box.scrollHeight;
    });
}
function onChatFileChange(){
  let f = document.getElementById("chat-file");
  let label = document.getElementById("chat-file-name");
  let btn = document.getElementById("chat-file-clear");
  if(f && f.files.length > 0){
    if(label) label.textContent = f.files[0].name;
    if(btn) btn.style.display = "inline-block";
  } else {
    if(label) label.textContent = "";
    if(btn) btn.style.display = "none";
  }
}
function clearChatFile(){
  let f = document.getElementById("chat-file");
  if(f) f.value = "";
  let label = document.getElementById("chat-file-name");
  if(label) label.textContent = "";
  let btn = document.getElementById("chat-file-clear");
  if(btn) btn.style.display = "none";
}
function sendChat(){
  let input = document.getElementById("chat-input");
  let box = document.getElementById("chat-box");
  let fileInput = document.getElementById("chat-file");
  if(!input || !box) return;
  let msg = input.value.trim();
  let file = (fileInput && fileInput.files.length > 0) ? fileInput.files[0] : null;
  if(!msg && !file) return;
  let show = "<p><b>Bạn:</b> " + msg;
  if(file){
    let url = URL.createObjectURL(file);
    if(file.type.indexOf("image/") === 0) show += '<br><img src="' + url + '" style="max-width:100%;border-radius:12px;margin-top:6px">';
    else show += '<br><video src="' + url + '" controls style="max-width:100%;border-radius:12px;margin-top:6px"></video>';
  }
  show += "</p>";
  box.innerHTML += show;
  box.scrollTop = box.scrollHeight;
  input.value = "";
  let after = function(status){
    if(status !== 200){ showFavToast("Gửi lỗi (" + status + "), thử lại nhé"); return; }
    clearChatFile();
    loadChatHistory();
  };
  if(file){
    let data = new FormData();
    data.append("message", msg);
    data.append("productName", window.currentProduct || "");
    data.append("chatFile", file);
    fetch("/shopaoquan/chat", {method: "POST", body: data})
      .then(function(r){ after(r.status); })
      .catch(function(){ showFavToast("Gửi lỗi, thử lại nhé"); });
  } else {
    fetch("/shopaoquan/chat", {
      method: "POST",
      headers: {"Content-Type": "application/x-www-form-urlencoded"},
      body: "message=" + encodeURIComponent(msg) + "&productName=" + encodeURIComponent(window.currentProduct || "")
    })
      .then(function(r){ after(r.status); })
      .catch(function(){ showFavToast("Gửi lỗi, thử lại nhé"); });
  }
  let reply = "Shop đã nhận tin nhắn của bạn, Admin sẽ trả lời sớm nhé.";
  if(msg.toLowerCase().includes("momo")) reply = "Bạn thanh toán bằng ví MoMo của bạn, tiền sẽ tự động chuyển vào tài khoản shop nhé.";
  else if(msg.toLowerCase().includes("ship")) reply = "Phí ship 30.000đ, miễn phí khi đơn từ 500.000đ nhé.";
  else if(msg.toLowerCase().includes("size")) reply = "Bạn xem bảng kích thước size ở trang chi tiết sản phẩm nhé.";
  else if(msg.toLowerCase().includes("đổi") || msg.toLowerCase().includes("trả")) reply = "Bạn được đổi/trả trong 7 ngày nếu sản phẩm lỗi hoặc giao sai nhé.";
  box.innerHTML += "<p><b>Shop:</b> " + reply + "</p>";
  box.scrollTop = box.scrollHeight;
}
document.addEventListener("DOMContentLoaded", function(){
  try{
    let favs = JSON.parse(localStorage.getItem(favKey()) || "[]");
    document.querySelectorAll(".fav-btn").forEach(function(btn){
      let id = btn.getAttribute("data-id");
      let found = favs.some(function(f){ return (f.id || f) == id; });
      if(found) btn.textContent = "Đã yêu thích";
    });
  }catch(e){}
  loadChatHistory();
});