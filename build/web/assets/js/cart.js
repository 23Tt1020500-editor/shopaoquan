function cartKey(){
  return "cart_" + (window.currentUserId || "guest");
}
let cart = JSON.parse(localStorage.getItem(cartKey()) || "[]");
function saveCart(){localStorage.setItem(cartKey(), JSON.stringify(cart));}
function basePath(){
  return window.location.pathname.startsWith("/shopaoquan/") ? "/shopaoquan" : "";
}
function imgSrc(image){
  if(!image) return "";
  if(image.startsWith("http")) return image;
  let file = image.split("/").pop();
  return basePath() + "/assets/images/" + file;
}
function addToCart(id, name, price, image, size){
  if(!window.isLoggedIn){
    showToast("Bạn cần đăng nhập để thêm vào giỏ hàng");
    setTimeout(function(){ window.location.href = basePath() + "/login"; }, 800);
    return;
  }
  size = size || "M";
  let item = cart.find(i => i.id == id && i.size == size);
  if(item){item.qty++;}
  else{cart.push({id:id, name:name, price:price, image:image, size:size, qty:1});}
  saveCart();
  showToast("Đã thêm vào giỏ hàng");
  updateCartCount();
}
function changeQty(id, size, delta){
  let item = cart.find(i => i.id == id && i.size == size);
  if(!item) return;
  item.qty += delta;
  if(item.qty <= 0) cart = cart.filter(i => !(i.id == id && i.size == size));
  saveCart(); renderCart(); updateCartCount();
}
function removeFromCart(id, size){
  cart = cart.filter(i => !(i.id == id && i.size == size));
  saveCart(); renderCart(); updateCartCount();
}
function updateCartCount(){
  let el = document.getElementById("cart-count");
  if(!el) return;
  if(!window.isLoggedIn){ el.textContent = 0; return; }
  el.textContent = cart.reduce((s,i)=>s+i.qty,0);
}
function showToast(msg){
  let t = document.createElement("div");
  t.textContent = msg;
  t.style.cssText = "position:fixed;left:50%;bottom:30px;transform:translateX(-50%);background:#2E4B3A;color:#fff;padding:12px 22px;border-radius:999px;z-index:9999;font-weight:700;box-shadow:0 8px 24px rgba(0,0,0,.25)";
  document.body.appendChild(t);
  setTimeout(()=>t.remove(), 2000);
}
function formatVND(n){return n.toLocaleString("vi-VN") + "đ";}
function renderCart(){
  let list = document.getElementById("cart-list");
  if(!list) return;
  if(cart.length === 0){list.innerHTML = "<p>Giỏ hàng trống</p>";}
  else{
    list.innerHTML = cart.map(i => `
      <div class="cart-item">
        <img src="${imgSrc(i.image)}" alt="${i.name}">
        <div style="flex:1">
          <b>${i.name}</b><br>
          <span>Size: ${i.size}</span><br>
          <span>${formatVND(i.price)}</span>
        </div>
        <button onclick="changeQty(${i.id},'${i.size}',-1)">-</button>
        <span>${i.qty}</span>
        <button onclick="changeQty(${i.id},'${i.size}',1)">+</button>
        <button onclick="removeFromCart(${i.id},'${i.size}')">Xóa</button>
      </div>`).join("");
  }
  let totalEl = document.getElementById("cart-total");
  if(totalEl) totalEl.textContent = formatVND(cart.reduce((s,i)=>s+i.price*i.qty,0));
}
document.addEventListener("DOMContentLoaded", ()=>{updateCartCount(); renderCart();});