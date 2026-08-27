package org.example.myblog;

import io.jsonwebtoken.Claims;
import org.example.entity.SuperConnection;
import org.example.entity.TokenUtil;
import org.json.JSONObject;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/LoadDraft")
public class LoadDraft extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        Claims claims = TokenUtil.parseToken(req, resp);
        if (claims != null) {
            int userId = (int) claims.get("userId");
            Connection conn = SuperConnection.getconn();
            String sql = "select * from userDraft where userId = ?";
            PreparedStatement ps = SuperConnection.getps(conn, sql, List.of(userId));
            ResultSet rs = null;
            try {
                rs = ps.executeQuery();
                JSONObject jsonObject = new JSONObject();
                if (rs.next()) {
                    String title = rs.getString("title");
                    String content = rs.getString("content");
                    jsonObject.put("state",true).put("title",title).put("content",content);
                    resp.getWriter().write(jsonObject.toString());
                } else {
                    jsonObject.put("state",true).put("message","查询失败！");
                    resp.getWriter().write(jsonObject.toString());
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doGet(req, resp);
    }
}
