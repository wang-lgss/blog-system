package org.example.myblog;

import io.jsonwebtoken.Claims;
import org.example.entity.SuperConnection;
import org.example.entity.TokenUtil;
import org.json.JSONArray;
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

@WebServlet("/LoadFollow")
public class LoadFollow extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        Claims claims = TokenUtil.parseToken(req, resp);
        if (claims != null) {
            int userId = (int) claims.get("userId");
            Connection conn = SuperConnection.getconn();
            String sql = "select * from userFollows " +
                    "join users on userFollows.followeeId = users.userId " +
                    "where followerId = ?";
            PreparedStatement ps = SuperConnection.getps(conn, sql, List.of(userId));
            try {
                ResultSet rs = ps.executeQuery();
                JSONArray jsonArray = new JSONArray();
                while (rs.next()) {
                    int followeeId = rs.getInt("followeeId");
                    String username = rs.getString("username");
                    String image = "http://localhost:8888/image/" + rs.getString("image");
                    String bio = rs.getString("bio");
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("userId",followeeId).put("isFollow",true)
                            .put("username",username).put("image",image).put("bio",bio);
                    jsonArray.put(jsonObject);
                }
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("state",true).put("userInfo",jsonArray);
                resp.getWriter().write(jsonObject.toString());
            } catch (SQLException e) {
                throw new RuntimeException(e);
            } finally {
                SuperConnection.close(conn);
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doGet(req, resp);
    }
}
