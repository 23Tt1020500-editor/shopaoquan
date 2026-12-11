package controller;

import data.dao.Database;
import java.sql.*;
import java.text.NumberFormat;
import java.util.*;
import java.util.regex.*;
import jakarta.servlet.http.HttpSession;

public class AIAssistant {

  public static String answer(String message) {
    return answer(message, 0);
  }

  public static String answer(String message, HttpSession session) {
    int userId = 0;
    if (session != null) {
      Object uid = session.getAttribute("userId");
      if (uid instanceof Integer) userId = (Integer) uid;
      else if (uid != null) {
        try { userId = Integer.parseInt(uid.toString()); } catch (Exception ignored) {}
      }
    }
    return answer(message, userId);
  }

  public static String answer(String message, Connection con) {
    return answer(message, con, 0);
  }

  public static String answer(String message, int userId) {
    try (Connection con = Database.getConnection()) {
      return answer(message, con, userId);
    } catch (Exception e) {
      return null;
    }
  }

  public static String answer(String message, Connection con, int userId) {
    if (message == null || con == null) return null;
    String m = message.toLowerCase().trim();
    String n = removeAccent(m);
    try {
      // 1. Cám ơn -> trả lời lịch sự, KHÔNG tìm sản phẩm
      if (n.contains("cam on") || n.contains("thank")) {
        return "Không có gì đâu ạ, cảm ơn bạn đã ghé shop nhé. Bạn cần tìm thêm gì cứ nhắn mình!";
      }
      // 2. Chào hỏi
      if (isGreeting(n)) {
        return "Chào bạn, mình là trợ lý của Shop Áo Quần.<br>Bạn cần tìm sản phẩm, hỏi giá, kiểm tra đơn hàng hay cần tư vấn gì cứ nhắn mình nhé!";
      }
      // 3. Đổi trả / hoàn tiền
      if (n.contains("hoan hang") || n.contains("tra hang") || n.contains("doi tra")
          || n.contains("hoan tien") || n.contains("tra lai")) {
        return "Để đổi/trả hàng, bạn vào mục Đơn hàng, chọn đơn đã giao thành công, bấm Hoàn hàng, chọn lý do (giao sai sản phẩm / sản phẩm bị lỗi / khác mô tả), nhập số tài khoản ngân hàng để shop hoàn tiền, và gửi kèm ảnh + video mở hàng.<br>Sau khi shop duyệt, tiền sẽ được hoàn về tài khoản bạn đã nhập.";
      }
      // 4. Vận chuyển / phí ship
      if (n.contains("ship") || n.contains("giao hang") || n.contains("van chuyen")
          || n.contains("phi ship") || n.contains("bao lau") || n.contains("khi nao giao")) {
        return "Phí ship là 30.000đ, miễn phí ship cho đơn từ 500.000đ trở lên.<br>Shop giao hàng trong 2-4 ngày làm việc tùy khu vực. Bạn có thể xem trạng thái giao hàng trong mục Đơn hàng nhé.";
      }
      // 5. Thanh toán
      if (n.contains("thanh toan") || n.contains("momo") || n.contains("chuyen khoan")
          || n.contains("ngan hang") || n.contains("cod") || n.contains("tra tien")) {
        return "Shop hỗ trợ thanh toán bằng MoMo, chuyển khoản ngân hàng và COD (thanh toán khi nhận hàng).<br>Bạn thanh toán bằng ví MoMo hoặc tài khoản ngân hàng của mình, tiền sẽ tự động về tài khoản shop sau khi bạn bấm thanh toán.";
      }
      // 6. Voucher
      if (n.contains("voucher") || n.contains("ma giam") || n.contains("khuyen mai")
          || n.contains("giam gia")) {
        return voucherList(con);
      }
      // 7. Tra cứu đơn hàng
      if (n.contains("don hang") || n.contains("kiem tra don") || n.contains("tra cuu")
          || n.contains("ma don") || n.contains("tinh trang don")) {
        return orderStatus(n, con, userId);
      }
      // 8. Cách đặt hàng
      if (n.contains("dat hang") || n.contains("mua hang") || n.contains("cach dat")
          || n.contains("cach mua") || n.contains("order")) {
        return "Để đặt hàng, bạn chọn sản phẩm, chọn size, bấm Thêm vào giỏ hoặc Mua ngay, rồi vào Giỏ hàng để thanh toán.<br>Bạn cần đăng nhập trước khi đặt hàng nhé.";
      }
      // 9. Phối đồ
      if (n.contains("phoi do") || n.contains("mix do") || n.contains("goi y do")) {
        return "Bạn vào mục Phối đồ ở menu trên cùng, chọn dịp mặc và ngân sách, shop sẽ gợi ý cả bộ cho bạn nhé.<br><a href=\"outfit\">Mở trang Phối đồ</a>";
      }
      // 10. Địa chỉ / liên hệ
      if (n.contains("dia chi") || n.contains("o dau") || n.contains("lien he")
          || n.contains("so dien thoai") || n.contains("hotline") || n.contains("shop o dau")) {
        return "Shop Áo Quần bán online, bạn đặt hàng trên web là shop giao tận nơi nhé.<br>Bạn cần hỗ trợ thêm thì cứ nhắn ở đây, shop sẽ trả lời.";
      }
      // 11. Tìm sản phẩm (mặc định)
      return searchProducts(n, con);
    } catch (Exception e) {
      return null;
    }
  }

  private static String voucherList(Connection con) throws Exception {
    StringBuilder sb = new StringBuilder("Shop đang có các mã giảm giá sau:<br>");
    PreparedStatement ps = con.prepareStatement(
      "SELECT code, discount_percent, discount_amount, min_order, free_ship FROM vouchers ORDER BY id");
    ResultSet rs = ps.executeQuery();
    int count = 0;
    while (rs.next()) {
      count++;
      String code = rs.getString("code");
      int pct = rs.getInt("discount_percent");
      int amt = rs.getInt("discount_amount");
      int min = rs.getInt("min_order");
      int freeShip = rs.getInt("free_ship");
      sb.append("• <b>").append(code).append("</b> - ");
      if (freeShip == 1) sb.append("miễn phí ship");
      else if (pct > 0) sb.append("giảm ").append(pct).append("%");
      else if (amt > 0) sb.append("giảm ").append(fmt(amt));
      if (min > 0) sb.append(" (đơn từ ").append(fmt(min)).append(")");
      sb.append("<br>");
    }
    if (count == 0) return "Hiện shop chưa có mã giảm giá nào, bạn theo dõi shop để nhận mã mới nhé!";
    sb.append("Bạn nhập mã ở trang thanh toán để được giảm giá nhé.");
    return sb.toString();
  }

  private static String orderStatus(String n, Connection con, int userId) throws Exception {
    Matcher num = Pattern.compile("\\d+").matcher(n);
    if (!num.find()) {
      return "Bạn cho mình xin mã đơn hàng (số đơn) để mình kiểm tra giúp bạn nhé. Mã đơn nằm trong mục Đơn hàng của tôi.";
    }
    int orderId = Integer.parseInt(num.group());
    PreparedStatement ps = con.prepareStatement(
      "SELECT status, total, created_at FROM orders WHERE id=? AND user_id=?");
    ps.setInt(1, orderId);
    ps.setInt(2, userId);
    ResultSet rs = ps.executeQuery();
    if (rs.next()) {
      return "Đơn hàng #" + orderId + " của bạn đang ở trạng thái: <b>"
        + rs.getString("status") + "</b>.<br>Tổng tiền: " + fmt(rs.getInt("total"))
        + ".<br>Bạn xem chi tiết tại <a href=\"order-detail?id=" + orderId + "\">đơn hàng #" + orderId + "</a> nhé.";
    }
    return "Mình không tìm thấy đơn hàng #" + orderId + " của bạn. Bạn kiểm tra lại mã đơn trong mục Đơn hàng của tôi nhé.";
  }

  private static String searchProducts(String n, Connection con) throws Exception {
    int minPrice = 0, maxPrice = 0;
    Matcher duoi = Pattern.compile("duoi\\s*([0-9][0-9\\.,]*)\\s*(k|nghin|trieu)?").matcher(n);
    if (duoi.find()) maxPrice = parsePrice(duoi.group(1), duoi.group(2));
    Matcher tren = Pattern.compile("tren\\s*([0-9][0-9\\.,]*)\\s*(k|nghin|trieu)?").matcher(n);
    if (tren.find()) minPrice = parsePrice(tren.group(1), tren.group(2));
    Matcher tu = Pattern.compile("tu\\s*([0-9][0-9\\.,]*)\\s*(k|nghin|trieu)?\\s*den\\s*([0-9][0-9\\.,]*)\\s*(k|nghin|trieu)?").matcher(n);
    if (tu.find()) {
      minPrice = parsePrice(tu.group(1), tu.group(2));
      maxPrice = parsePrice(tu.group(3), tu.group(4));
    }
    String kw = n.replaceAll("(duoi|tren|tu|den)\\s*[0-9][0-9\\.,]*\\s*(k|nghin|trieu)?", " ");
    String[] stop = {"tim", "kiem", "cho", "minh", "cai", "chiec", "giup", "e", "voi", "a",
      "shop", "oi", "nha", "nhe", "gia", "san", "pham", "ban", "co", "khong", "nao", "gi",
      "muon", "can", "xem", "lay", "mot", "em", "anh", "chi", "duoi", "tren", "tu", "den"};
    Set<String> stopSet = new HashSet<>(Arrays.asList(stop));
    List<String> keys = new ArrayList<>();
    for (String w : kw.split("\\s+")) {
      w = w.trim();
      if (w.length() > 1 && !stopSet.contains(w)) keys.add(w);
    }
    StringBuilder sql = new StringBuilder(
      "SELECT p.id, p.name, p.price, p.stock FROM products p LEFT JOIN categories c ON c.id=p.category_id WHERE p.stock > 0");
    List<Object> params = new ArrayList<>();
    if (!keys.isEmpty()) {
      sql.append(" AND (");
      for (int i = 0; i < keys.size(); i++) {
        if (i > 0) sql.append(" OR ");
        sql.append("(p.name LIKE ? OR c.name LIKE ?)");
        params.add("%" + keys.get(i) + "%");
        params.add("%" + keys.get(i) + "%");
      }
      sql.append(")");
    }
    if (minPrice > 0) { sql.append(" AND p.price >= ?"); params.add(minPrice); }
    if (maxPrice > 0) { sql.append(" AND p.price <= ?"); params.add(maxPrice); }
    sql.append(" ORDER BY p.price ASC");
    PreparedStatement ps = con.prepareStatement(sql.toString());
    for (int i = 0; i < params.size(); i++) {
      Object p = params.get(i);
      if (p instanceof Integer) ps.setInt(i + 1, (Integer) p);
      else ps.setString(i + 1, (String) p);
    }
    ResultSet rs = ps.executeQuery();
    List<String[]> rows = new ArrayList<>();
    while (rs.next()) {
      rows.add(new String[]{String.valueOf(rs.getInt("id")), rs.getString("name"),
        String.valueOf(rs.getInt("price")), String.valueOf(rs.getInt("stock"))});
    }
    if (rows.isEmpty()) return null;
    StringBuilder sb = new StringBuilder();
    if (maxPrice > 0 && minPrice == 0) sb.append("Mình tìm thấy ").append(rows.size()).append(" sản phẩm dưới ").append(fmt(maxPrice)).append(":<br>");
    else if (minPrice > 0 && maxPrice == 0) sb.append("Mình tìm thấy ").append(rows.size()).append(" sản phẩm trên ").append(fmt(minPrice)).append(":<br>");
    else if (minPrice > 0 && maxPrice > 0) sb.append("Mình tìm thấy ").append(rows.size()).append(" sản phẩm từ ").append(fmt(minPrice)).append(" đến ").append(fmt(maxPrice)).append(":<br>");
    else sb.append("Mình tìm thấy ").append(rows.size()).append(" sản phẩm:<br>");
    int show = Math.min(3, rows.size());
    for (int i = 0; i < show; i++) {
      String[] r = rows.get(i);
      sb.append("• <a href=\"product-detail?id=").append(r[0]).append("\">").append(r[1]).append("</a>")
        .append(" — ").append(fmt(Integer.parseInt(r[2]))).append(" (Còn ").append(r[3]).append(")<br>");
    }
    if (rows.size() > 3) sb.append("... và còn ").append(rows.size() - 3).append(" sản phẩm nữa.<br>");
    sb.append("Bạn bấm vào tên sản phẩm để xem chi tiết nhé.");
    return sb.toString();
  }

  private static int parsePrice(String num, String unit) {
    try {
      String t = num.replace(".", "").replace(",", "");
      int v = Integer.parseInt(t);
      if (unit == null) return v;
      if (unit.equals("k") || unit.equals("nghin")) return v * 1000;
      if (unit.equals("trieu")) return v * 1000000;
      return v;
    } catch (Exception e) {
      return 0;
    }
  }

  private static boolean isGreeting(String n) {
    for (String w : n.split("\\s+")) {
      if (w.equals("hi") || w.equals("hello") || w.equals("hey") || w.equals("chao") || w.equals("xin")) return true;
    }
    return n.contains("xin chao");
  }

  private static String removeAccent(String s) {
    if (s == null) return "";
    String t = java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD);
    t = t.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
    t = t.replace('đ', 'd').replace('Đ', 'D');
    return t;
  }

  private static String fmt(int price) {
    return NumberFormat.getInstance(new java.util.Locale("vi", "VN")).format(price) + "đ";
  }
}