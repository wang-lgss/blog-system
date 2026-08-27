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

@WebServlet("/LoadUserFollow")
public class LoadUserFollow extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        Claims claims = TokenUtil.parseToken(req, resp);
        if (claims != null) {
            int userId = (int) claims.get("userId");
            JSONObject jsonObject = new JSONObject(GetJsonData.get(req.getReader()));
            String author = jsonObject.getString("author");
            jsonObject.clear();
            Connection conn = SuperConnection.getconn();
            String sql = "select * from userFollows where followerId = ? and followeeId = " +
                    "(select userId from users where username = ?)";
            PreparedStatement ps = SuperConnection.getps(conn, sql, List.of(userId, author));
            ResultSet rs = null;
            try {
                rs = ps.executeQuery();
                boolean isFollow = false;
                if (rs.next()) {
                    isFollow = true;
                }
                jsonObject.put("state",true).put("isFollow",isFollow);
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
