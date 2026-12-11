package controller;

import data.dao.Database;
import jakarta.servlet.http.HttpSession;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AIAssistant {

    // Trả về câu trả lời của AI, hoặc null nếu AI không giải quyết được.
    public static String answer(String msg, HttpSession session) {
        if (msg == null) {
            return null;
        }
        msg = msg.trim();
        if (msg.isEmpty()) {
            return null;
        }
        String q = norm(msg);

        boolean isGreeting = q.contains("xin chao") || q.contains("chao shop") || q.contains("chao ban");
        if (!isGreeting) {
            for (String w : q.split("\\s+")) {
                if (w.equals("hi") || w.equals("hello") || w.equals("chao") || w.equals("hey")) {
                    isGreeting = true;
                    break;
                }
            }
        }
        if (isGreeting) {
            return "Xin chào bạn! Mình là trợ lý AI của Shop Áo Quần.<br>"
                    + "Mình có thể giúp bạn:<br>"
                    + "• Tìm sản phẩm (ví dụ: \"áo hoodie\", \"quần jean dưới 500k\")<br>"
                    + "• Xem giá và còn hàng (ví dụ: \"áo len cổ lọ còn hàng không\")<br>"
                    + "• Tra đơn hàng (ví dụ: \"tra đơn 10\")<br>"
                    + "• Xem voucher, phí ship, đổi trả và thanh toán.<br>"
                    + "Bạn cần tìm gì nè?";
        }

        if (q.contains("don hang") || q.contains("tra don") || q.contains("trang thai don")
                || q.contains("kiem tra don") || q.contains("don cua toi")) {
            return orderStatus(msg, session);
        }

        if (q.contains("dat hang") || q.contains("mua hang") || q.contains("dat mua") || q.contains("cach dat")) {
            return "Để đặt hàng:<br>"
                    + "1. Chọn sản phẩm, chọn size, bấm \"Thêm vào giỏ\" hoặc \"Mua ngay\".<br>"
                    + "2. Vào Giỏ hàng, bấm Đặt hàng.<br>"
                    + "3. Điền tên, số điện thoại, địa chỉ, chọn thanh toán (MoMo / chuyển khoản / COD) rồi bấm Đặt hàng.<br>"
                    + "Sau khi đặt xong, shop sẽ tự chuyển tới trang \"Đơn hàng của tôi\" để bạn theo dõi.";
        }

        if (q.contains("voucher") || q.contains("ma giam") || q.contains("khuyen mai") || q.contains("giam gia")) {
            return voucherList();
        }

        if (q.contains("phi ship") || q.contains("phi giao") || q.contains("giao hang")
                || q.contains("van chuyen") || q.contains("ship")) {
            return "Phí ship của shop là 30.000đ cho mỗi đơn.<br>"
                    + "Đơn từ 500.000đ trở lên được miễn phí ship.<br>"
                    + "Shop giao hàng qua Giao hàng nhanh, Giao hàng tiết kiệm, Viettel Post, J&T, Ninja Van, Best Express hoặc tự giao.";
        }

        if (q.contains("doi tra") || q.contains("hoan hang") || q.contains("tra hang") || q.contains("hoan tien")) {
            return "Bạn có thể yêu cầu hoàn hàng khi đơn đã giao thành công (trạng thái \"Đã giao\").<br>"
                    + "Vào \"Đơn hàng của tôi\" > mở đơn đó > chọn lý do (giao sai sản phẩm / sản phẩm bị lỗi / khác mô tả), nhập số tài khoản ngân hàng để shop hoàn tiền, và gửi kèm ảnh + video mở hàng.<br>"
                    + "Sau khi shop duyệt, tiền sẽ được hoàn về tài khoản bạn đã nhập.";
        }

        if (q.contains("thanh toan") || q.contains("momo") || q.contains("chuyen khoan")
                || q.contains("cod") || q.contains("tra tien")) {
            return "Shop nhận 3 hình thức thanh toán:<br>"
                    + "• MoMo (ví của bạn)<br>"
                    + "• Chuyển khoản ngân hàng (tài khoản của bạn)<br>"
                    + "• COD - trả tiền khi nhận hàng.<br>"
                    + "Bạn chỉ cần nhập ví/tài khoản của mình lúc đặt hàng, tiền sẽ tự về tài khoản shop.";
        }

        if (q.contains("phoi do") || q.contains("mac gi") || q.contains("goi y bo do") || q.contains("tu van mac")) {
            return "Bạn thử tính năng Phối đồ của shop nhé: chọn dịp mặc (đi làm, đi chơi, dự tiệc, thể thao) và ngân sách, shop sẽ gợi ý cả bộ cho bạn.<br>"
                    + "Mở tại: <a href=\"outfit\">Phối đồ</a>";
        }

        if (q.contains("dia chi") || q.contains("lien he") || q.contains("o dau") || q.contains("shop o dau")) {
            return "Shop Áo Quần bán online, bạn đặt hàng trên web là được. Có gì cần hỗ trợ thêm thì nhắn qua mục \"Chat với shop\" để gặp nhân viên nhé.";
        }

        return productAnswer(msg, q);
    }

    private static String orderStatus(String msg, HttpSession session) {
        Object uidObj = session.getAttribute("userId");
        if (uidObj == null) {
            return "Để tra đơn hàng, bạn cần đăng nhập trước nhé.<br>Mở tại: <a href=\"login\">Đăng nhập</a>";
        }
        int userId;
        if (uidObj instanceof Number) {
            userId = ((Number) uidObj).intValue();
        } else {
            try {
                userId = Integer.parseInt(uidObj.toString());
            } catch (NumberFormatException ex) {
                return "Để tra đơn hàng, bạn cần đăng nhập trước nhé.<br>Mở tại: <a href=\"login\">Đăng nhập</a>";
            }
        }
        String role = (String) session.getAttribute("userRole");
        Matcher m = Pattern.compile("\\d+").matcher(msg);
        if (!m.find()) {
            return null;
        }
        int orderId = Integer.parseInt(m.group());
        String sql = "SELECT user_id, status, total, created_at FROM orders WHERE id = ?";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                int owner = rs.getInt("user_id");
                boolean isAdmin = "Admin".equals(role);
                if (!isAdmin && owner != userId) {
                    return null;
                }
                String status = rs.getString("status");
                long total = rs.getLong("total");
                java.sql.Timestamp created = rs.getTimestamp("created_at");
                return "Đơn số " + orderId + ":<br>"
                        + "• Trạng thái: " + esc(status) + "<br>"
                        + "• Tổng tiền: " + fmt(total) + "đ<br>"
                        + "• Đặt lúc: " + created + "<br>"
                        + "Xem chi tiết tại: <a href=\"order-detail?id=" + orderId + "\">Đơn " + orderId + "</a>";
            }
        } catch (Exception e) {
            return null;
        }
    }

    private static String voucherList() {
        String sql = "SELECT code, discount_percent, discount_amount, min_order, free_ship FROM vouchers ORDER BY code";
        StringBuilder sb = new StringBuilder("Các mã giảm giá của shop:<br>");
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            boolean any = false;
            while (rs.next()) {
                any = true;
                String code = rs.getString("code");
                int pct = rs.getInt("discount_percent");
                int amt = rs.getInt("discount_amount");
                int min = rs.getInt("min_order");
                boolean freeShip = rs.getBoolean("free_ship");
                sb.append("• ").append(esc(code)).append(": ");
                if (freeShip) {
                    sb.append("miễn phí ship");
                } else if (pct > 0) {
                    sb.append("giảm ").append(pct).append("%");
                } else if (amt > 0) {
                    sb.append("giảm ").append(fmt(amt)).append("đ");
                } else {
                    sb.append("ưu đãi");
                }
                if (min > 0) {
                    sb.append(" (đơn từ ").append(fmt(min)).append("đ)");
                }
                sb.append("<br>");
            }
            if (!any) {
                sb.append("Hiện shop chưa có mã nào.");
            }
            return sb.toString();
        } catch (Exception e) {
            return null;
        }
    }

    private static String productAnswer(String origMsg, String q) {
        Long maxPrice = null;
        Long minPrice = null;

        Matcher mRange = Pattern.compile("tu\\s*([0-9]+(?:[.,][0-9]+)?)\\s*(tr|k)?\\s*den\\s*([0-9]+(?:[.,][0-9]+)?)\\s*(tr|k)?").matcher(q);
        if (mRange.find()) {
            minPrice = parseMoney(mRange.group(1), mRange.group(2));
            maxPrice = parseMoney(mRange.group(3), mRange.group(4));
        } else {
            Matcher mUnder = Pattern.compile("duoi\\s*([0-9]+(?:[.,][0-9]+)?)\\s*(tr|k)?").matcher(q);
            if (mUnder.find()) {
                maxPrice = parseMoney(mUnder.group(1), mUnder.group(2));
            }
            Matcher mOver = Pattern.compile("(tren|tu)\\s*([0-9]+(?:[.,][0-9]+)?)\\s*(tr|k)?").matcher(q);
            if (mOver.find()) {
                minPrice = parseMoney(mOver.group(2), mOver.group(3));
            }
        }
        if (maxPrice == null && minPrice == null) {
            Matcher mBare = Pattern.compile("([0-9]+(?:[.,][0-9]+)?)\\s*(k|tr)\\b").matcher(q);
            if (mBare.find()) {
                maxPrice = parseMoney(mBare.group(1), mBare.group(2));
            }
        }

        String cleaned = q;
        cleaned = cleaned.replaceAll("tu\\s*[0-9]+(?:[.,][0-9]+)?\\s*(tr|k)?\\s*den\\s*[0-9]+(?:[.,][0-9]+)?\\s*(tr|k)?", " ");
        cleaned = cleaned.replaceAll("(duoi|tren|tu)\\s*[0-9]+(?:[.,][0-9]+)?\\s*(tr|k)?", " ");
        cleaned = cleaned.replaceAll("[0-9]+(?:[.,][0-9]+)?\\s*(k|tr)\\b", " ");
        cleaned = cleaned.replaceAll("[0-9]+", " ");
        cleaned = cleaned.replaceAll("[^a-z ]", " ");
        Set<String> stop = new HashSet<>();
        String[] stops = {"co", "khong", "gia", "bao", "nhieu", "tim", "muon", "mua", "xem", "cho", "toi", "minh",
                "shop", "ban", "con", "hang", "cai", "chiec", "san", "pham", "nao", "la", "ma", "the", "voi",
                "va", "o", "a", "em", "anh", "chi", "duoi", "tren", "tu", "den", "tro", "len", "k", "tr",
                "dong", "d", "tien", "het", "gi", "vay", "giup"};
        for (String s : stops) {
            stop.add(s);
        }
        List<String> keywords = new ArrayList<>();
        for (String w : cleaned.split("\\s+")) {
            if (w.length() >= 2 && !stop.contains(w) && !keywords.contains(w)) {
                keywords.add(w);
            }
        }

        List<Product> all = loadProducts();
        if (all.isEmpty()) {
            return null;
        }
        if (keywords.isEmpty() && maxPrice == null && minPrice == null) {
            return null;
        }

        List<Scored> scored = new ArrayList<>();
        for (Product p : all) {
            if (maxPrice != null && p.price > maxPrice) {
                continue;
            }
            if (minPrice != null && p.price < minPrice) {
                continue;
            }
            String hay = norm(p.name) + " " + norm(p.category == null ? "" : p.category);
            int score = 0;
            for (String kw : keywords) {
                if (hay.contains(kw)) {
                    score++;
                }
            }
            if (keywords.isEmpty() || score > 0) {
                scored.add(new Scored(p, score));
            }
        }

        if (scored.isEmpty()) {
            return null;
        }

        boolean cheapFirst = q.contains(" re") || q.contains("gia re") || q.contains("re nhat");
        boolean expensiveFirst = q.contains("dat") || q.contains("cao cap") || q.contains("xin");
        scored.sort((a, b) -> {
            if (a.score != b.score) {
                return Integer.compare(b.score, a.score);
            }
            if (cheapFirst) {
                return Long.compare(a.p.price, b.p.price);
            }
            if (expensiveFirst) {
                return Long.compare(b.p.price, a.p.price);
            }
            return Long.compare(a.p.price, b.p.price);
        });

        int show = Math.min(3, scored.size());
        StringBuilder sb = new StringBuilder();
        sb.append("Mình tìm thấy ").append(scored.size()).append(" sản phẩm");
        if (maxPrice != null) {
            sb.append(" dưới ").append(fmt(maxPrice)).append("đ");
        }
        if (minPrice != null) {
            sb.append(" từ ").append(fmt(minPrice)).append("đ");
        }
        sb.append(":<br>");
        for (int i = 0; i < show; i++) {
            Product p = scored.get(i).p;
            sb.append("• <a href=\"product-detail?id=").append(p.id).append("\">")
              .append(esc(p.name)).append("</a>")
              .append(" — ").append(fmt(p.price)).append("đ")
              .append(p.stock > 0 ? " (Còn " + p.stock + ")" : " (Hết hàng)")
              .append("<br>");
        }
        if (scored.size() > show) {
            sb.append("... và còn ").append(scored.size() - show).append(" sản phẩm nữa.<br>");
        }
        sb.append("Bạn bấm vào tên sản phẩm để xem chi tiết nhé.");
        return sb.toString();
    }

    private static class Product {
        int id;
        String name;
        long price;
        int stock;
        String category;
    }

    private static class Scored {
        Product p;
        int score;

        Scored(Product p, int score) {
            this.p = p;
            this.score = score;
        }
    }

    private static List<Product> loadProducts() {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT p.id, p.name, p.price, p.stock, c.name AS cat "
                + "FROM products p LEFT JOIN categories c ON c.id = p.category_id";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Product p = new Product();
                p.id = rs.getInt("id");
                p.name = rs.getString("name");
                p.price = rs.getLong("price");
                p.stock = rs.getInt("stock");
                p.category = rs.getString("cat");
                list.add(p);
            }
        } catch (Exception e) {
            // trả về danh sách đang có (có thể rỗng)
        }
        return list;
    }

    private static Long parseMoney(String num, String suffix) {
        if (num == null) {
            return null;
        }
        try {
            if ("k".equals(suffix) || "tr".equals(suffix)) {
                double v = Double.parseDouble(num.replace(",", "."));
                long mult = "k".equals(suffix) ? 1000L : 1000000L;
                return (long) (v * mult);
            }
            String n = num.replace(".", "").replace(",", "");
            long v = Long.parseLong(n);
            if (v < 1000) {
                return v * 1000L;
            }
            return v;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String norm(String s) {
        if (s == null) {
            return "";
        }
        String n = Normalizer.normalize(s, Normalizer.Form.NFD);
        n = n.replaceAll("\\p{M}", "");
        n = n.replace('đ', 'd').replace('Đ', 'D');
        return n.toLowerCase().trim().replaceAll("\\s+", " ");
    }

    private static String esc(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    private static String fmt(long n) {
        return String.format("%,d", n).replace(',', '.');
    }
}