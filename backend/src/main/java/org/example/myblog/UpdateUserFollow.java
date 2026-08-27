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
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/UpdateUserFollow")
public class UpdateUserFollow extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        Claims claims = TokenUtil.parseToken(req, resp);
        if (claims != null) {
            int userId = (int) claims.get("userId");
            JSONObject jsonObject = new JSONObject(GetJsonData.get(req.getReader()));
            boolean isFollow = jsonObject.getBoolean("isFollow");
            String author = jsonObject.getString("author");
            jsonObject.clear();
            Connection conn = SuperConnection.getconn();
            {
                String sql = "select * from users where userId = ? and username = ?";
                PreparedStatement ps = SuperConnection.getps(conn, sql, List.of(userId, author));
                try {
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) {
                        jsonObject.put("state",false).put("message","不能关注自己！");
                        resp.getWriter().write(jsonObject.toString());
                        SuperConnection.close(conn);
                        return;
                    }
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
            String sql = "";
            if (isFollow) {
                sql = "INSERT IGNORE userFollows (followerId,followeeId) " +
                        "select ?,userId from users where username = ?";
            } else {
                sql = "delete from userFollows where followerId = ? and " +
                        "followeeId = (select userId from users where username = ?)";
            }
            PreparedStatement ps = SuperConnection.getps(conn, sql, List.of(userId, author));
            try {
                ps.executeUpdate();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            } finally {
                SuperConnection.close(conn);
            }
            jsonObject.put("state",true);
            resp.getWriter().write(jsonObject.toString());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doGet(req, resp);
    }
}
