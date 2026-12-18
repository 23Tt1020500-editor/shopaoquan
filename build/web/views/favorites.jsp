<%@page contentType="text/html" pageEncoding="UTF-8"%>
<jsp:include page="/inc/header.jsp"/>
<jsp:include page="/inc/navbar.jsp"/>
<div style="padding:24px 32px">
  <h1>SP yêu thích</h1>
  <div id="fav-list" class="product-grid" style="padding:0"></div>
  <p id="fav-empty" style="display:none">Bạn chưa yêu thích sản phẩm nào. Mở trang chủ để chọn nhé.</p>
</div>
<jsp:include page="/inc/footer.jsp"/>
<script>
function favKey(){
  return "favorites_" + (window.currentUserId || "guest");
}
let favs = JSON.parse(localStorage.getItem(favKey()) || "[]");
let list = document.getElementById("fav-list");
if(!favs || favs.length === 0){
  document.getElementById("fav-empty").style.display = "block";
} else {
  let html = "";
  for(let i = 0; i < favs.length; i++){
    let f = favs[i];
    let id = (f && (typeof f.id === "number" || typeof f.id === "string")) ? f.id : f;
    if(typeof id !== "number" && typeof id !== "string") continue;
    let name = (f && typeof f.name === "string") ? f.name : ("Sản phẩm #" + id);
    let price = (f && typeof f.price === "number") ? f.price.toLocaleString("vi-VN") + "đ" : "";
    let img = (f && typeof f.image === "string") ? f.image : "";
    let priceNum = (f && typeof f.price === "number") ? f.price : 0;
    html += '<div class="product-card">';
    if(img) html += '<a href="/shopaoquan/product-detail?id=' + id + '"><img src="' + img + '" alt="' + name + '"></a>';//day
    html += '<div class="info"><h3><a href="/shopaoquan/product-detail?id=' + id + '">' + name + '</a></h3>';
    html += '<p class="price">' + price + '</p>';
    html += '<button class="btn-pink" data-id="' + id + '" data-name="' + name + '" data-price="' + priceNum + '" data-image="' + img + '" onclick="addFavToCart(this)">Thêm vào giỏ</button> ';
    html += '<button class="fav-btn active" onclick="removeFav(' + i + ')">♥</button>';
    html += '</div></div>';
  }
  list.innerHTML = html;
}
function addFavToCart(btn){
  addToCart(btn.getAttribute("data-id"), btn.getAttribute("data-name"), btn.getAttribute("data-price"), btn.getAttribute("data-image"));
}
function removeFav(i){
  let favs = JSON.parse(localStorage.getItem(favKey()) || "[]");
  favs.splice(i, 1);
  localStorage.setItem(favKey(), JSON.stringify(favs));
  location.reload();
}
</script>