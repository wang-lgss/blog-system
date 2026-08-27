package org.example.myblog;

import io.jsonwebtoken.Claims;
import org.example.entity.GetUploadPath;
import org.example.entity.SuperConnection;
import org.example.entity.TokenUtil;
import org.json.JSONObject;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;
import java.util.List;

@WebServlet("/LoadUserInfo")
public class LoadUserInfo extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        Claims claims = TokenUtil.parseToken(req, resp);
        if (claims != null) {
            int userId = (int) claims.get("userId");
            Connection conn = SuperConnection.getconn();
            String sql = "select * from users where userId = ?";
            PreparedStatement ps = SuperConnection.getps(conn, sql, List.of(userId));
            ResultSet rs = null;
            try {
                rs = ps.executeQuery();
                if (rs.next()) {
                    String username = rs.getString("username");
                    String image = rs.getString("image");
                    String account = rs.getString("account");
                    String email = rs.getString("email");
                    String bio = rs.getString("bio");
//                    String imgSrc = getImageStr(resp, image);
                    String imgSrc = getImageUrl(image);
                    if (imgSrc != null) {
                        email = getHideEmail(email);
                        JSONObject jsonObject = new JSONObject();
                        jsonObject.put("state", true).put("username", username)
                                .put("imgSrc", imgSrc).put("account", account)
                                .put("email", email).put("bio", bio);
                        resp.getWriter().write(jsonObject.toString());
                    }
                } else {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("state",false).put("message","数据查询失败！");
                    resp.getWriter().write(jsonObject.toString());
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            } finally {
                SuperConnection.close(conn,ps,rs);
            }

        }
    }

    private static String getHideEmail(String email) {
        StringBuilder em = new StringBuilder(email);
        int i = email.indexOf("@");
        if (i >= 5) {
            em.delete(1, 5);
            em.insert(1, "****");
        } else {
            int j = 4;
            while (true) {
                if (i == j) {
                    for (int k = 1; k < j; k++) {
                        em.setCharAt(k, '*');
                    }
                    break;
                } else {
                    j--;
                }
            }
        }
        return em.toString();
    }

    private String getImageStr(HttpServletResponse resp, String image) throws IOException {
        String imgSrc = null;
        System.out.println("imageName:" + image);
        File imageFile = new File(GetUploadPath.getUploadPath(getServletContext()),image);
        if (!imageFile.exists() || !imageFile.isFile()) {
            resp.sendError(404, "Image not found");
        } else {
            try (FileInputStream imageStream = new FileInputStream(imageFile)) {
                // 读取输入流中的字节数据
                byte[] imageBytes = imageStream.readAllBytes();
                // 将图片数据转换为 Base64 编码
                String imageBase64 = Base64.getEncoder().encodeToString(imageBytes);
                // 获取图片格式
                String imageExtension = image.substring(image.lastIndexOf('.') + 1);
                // 拼接形成前端image标签可直接使用的字符串
                imgSrc = "data:image/" + imageExtension + ";base64," + imageBase64;
            } catch (IOException e) {
                // 处理IO异常
                resp.sendError(500, "Server error");
            }
        }
        return imgSrc;
    }
    private String getImageUrl(String imageName) {
        return "http://localhost:8888/image/" + imageName;
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doGet(req, resp);
    }
}
