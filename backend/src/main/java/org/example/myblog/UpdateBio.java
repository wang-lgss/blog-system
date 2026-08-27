package org.example.myblog;

import io.jsonwebtoken.Claims;
import org.example.entity.GetJsonData;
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
import java.sql.SQLException;
import java.util.List;

@WebServlet("/UpdateBio")
public class UpdateBio extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        Claims claims = TokenUtil.parseToken(req, resp);
        if (claims != null) {
            int userId = (int) claims.get("userId");
            JSONObject jsonObject = new JSONObject(GetJsonData.get(req.getReader()));
            String bio = jsonObject.getString("bio");
            jsonObject.clear();
            if (bio.length() > 100) {
                jsonObject.put("state",false).put("message","内容不能超过100字");
                resp.getWriter().write(jsonObject.toString());
            } else {
                Connection conn = SuperConnection.getconn();
                String sql = "update users set bio = ? where userId = ?";
                PreparedStatement ps = SuperConnection.getps(conn, sql, List.of(bio, userId));
                try {
                    ps.executeUpdate();
                    jsonObject.put("state",true);
                    resp.getWriter().write(jsonObject.toString());
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                } finally {
                    SuperConnection.close(conn);
                }
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doGet(req, resp);
    }
}
