package controller;

import data.dao.Database;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;

@WebServlet("/chat")
@MultipartConfig(maxFileSize = 52428800)
public class ChatServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession(false);
        Object uidObj = (session == null) ? null : session.getAttribute("userId");
        if (uidObj == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        int userId;
        if (uidObj instanceof Number) {
            userId = ((Number) uidObj).intValue();
        } else {
            userId = Integer.parseInt(uidObj.toString());
        }

        String message = req.getParameter("message");//nhapnd
        if (message == null) {
            message = "";
        }
        message = message.trim();

        String productName = req.getParameter("productName");//nhantensp
        if (productName == null) {
            productName = req.getParameter("product");
        }
        if (productName == null) {
            productName = req.getParameter("product_name");//
        }
        if (productName == null) {
            productName = "";
        }

        String attachment = null;
        String attachmentType = null;
        Part filePart = getPart(req, "file");
        if (filePart == null) {
            filePart = getPart(req, "attachment");
        }
        if (filePart == null) {
            filePart = getPart(req, "image");
        }
        if (filePart != null && filePart.getSize() > 0) {
            String submitted = filePart.getSubmittedFileName();
            if (submitted != null && !submitted.isEmpty()) {
                String fileNameOnly = new File(submitted).getName();
                String uploadDir = getServletContext().getRealPath("/assets/chat");
                File dir = new File(uploadDir);
                if (!dir.exists()) {
                    dir.mkdirs();
                }
                filePart.write(uploadDir + File.separator + fileNameOnly);
                attachment = fileNameOnly;
                String ct = filePart.getContentType();
                if (ct != null && ct.startsWith("video")) {
                    attachmentType = "video";
                } else {
                    attachmentType = "image";
                }
                if (message.isEmpty()) {
                    message = "";
                }
            }
        }

        if (message.isEmpty() && attachment == null) {
            resp.sendRedirect(referer(req));
            return;
        }

        String sql = "INSERT INTO chat_messages (user_id, sender, message, product_name, attachment, attachment_type, is_read) VALUES (?, 'Khach', ?, ?, ?, ?, 0)";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, message);
            ps.setString(3, productName);
            ps.setString(4, attachment);
            ps.setString(5, attachmentType);
            ps.executeUpdate();
        } catch (Exception e) {
            // bỏ qua, vẫn chuyển tiếp
        }

        // AI tự trả lời (chỉ khi là tin nhắn chữ, không phải chỉ gửi file)
        String textForAI = message;
        if (textForAI.startsWith("[FILE:")) {
            textForAI = "";
        }
        if (!textForAI.isEmpty()) {
            String aiReply = null;
            try {
                aiReply = AIAssistant.answer(textForAI, session);
            } catch (Exception e) {
                aiReply = null;
            }
            if (aiReply == null) {
                aiReply = "Câu này mình chưa trả lời được, mình đã chuyển cho chủ shop rồi. Bạn đợi chủ shop trả lời trong khung chat này nhé.";
            }
            saveAiReply(userId, aiReply);
        }

        resp.sendRedirect(referer(req));
    }

    private void saveAiReply(int userId, String aiReply) {
        String sqlAI = "INSERT INTO chat_messages (user_id, sender, message, product_name, attachment, attachment_type, is_read) VALUES (?, 'AI', ?, '', NULL, NULL, 0)";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sqlAI)) {
            ps.setInt(1, userId);
            ps.setString(2, aiReply);
            ps.executeUpdate();
        } catch (Exception e) {
            // Nếu lưu bản dài không được thì lưu bản ngắn gọn để khách vẫn thấy trả lời
            String shortReply = "Mình đã nhận được tin nhắn của bạn. Bạn xem thêm sản phẩm ở trang chủ nhé, hoặc đợi chủ shop trả lời trong khung chat này.";
            try (Connection con = Database.getConnection();
                 PreparedStatement ps = con.prepareStatement(sqlAI)) {
                ps.setInt(1, userId);
                ps.setString(2, shortReply);
                ps.executeUpdate();
            } catch (Exception ignored) {
            }
        }
    }

    private Part getPart(HttpServletRequest req, String name) {
        try {
            return req.getPart(name);
        } catch (Exception e) {
            return null;
        }
    }

    private String referer(HttpServletRequest req) {
        String r = req.getHeader("Referer");
        if (r == null || r.isEmpty()) {
            r = req.getContextPath() + "/chat-page";
        }
        return r;
    }
}