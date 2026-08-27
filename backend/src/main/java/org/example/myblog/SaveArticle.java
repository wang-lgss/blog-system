package org.example.myblog;

import io.jsonwebtoken.Claims;
import org.example.entity.GetJsonData;
import org.example.entity.SuperConnection;
import org.example.entity.TokenUtil;
import org.example.entity.ValidationData;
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
import java.util.ArrayList;
import java.util.List;

@WebServlet("/SaveArticle")
public class SaveArticle extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        Claims claims = TokenUtil.parseToken(req, resp);
        if (claims != null) {
            int userId = (int) claims.get("userId");
            JSONObject jsonObject = new JSONObject(GetJsonData.get(req.getReader()));
            String title = jsonObject.getString("title");
            String content = jsonObject.getString("content");
            jsonObject.clear();
            ArrayList<String> errors = ValidationData.valArticle(title, content);
            Connection conn = SuperConnection.getconn();
            if (errors.isEmpty()) {
                try {
                    String selectSql = "select * from userDraft where userId = ?";
                    PreparedStatement selectPs = SuperConnection.getps(conn, selectSql, List.of(userId));
                    ResultSet rs = selectPs.executeQuery();
                    String sql;
                    if (rs.next()) {
                        sql = "update userDraft set title = ?, content = ? where userId = ?";
                    } else {
                        sql = "insert into userDraft (title, content, userId) values (?, ?, ?)";
                    }
                    PreparedStatement ps = SuperConnection.getps(conn, sql, List.of(title, content, userId));
                    ps.executeUpdate();
                    jsonObject.put("state",true);
                    resp.getWriter().write(jsonObject.toString());
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                } finally {
                    SuperConnection.close(conn);
                }

            } else {
                jsonObject.put("state",false).put("message",String.join("\n",errors));
                resp.getWriter().write(jsonObject.toString());
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doGet(req, resp);
    }
}
