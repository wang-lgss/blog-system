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
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.List;

@WebServlet("/LoadHistory")
public class LoadHistory extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        Claims claims = TokenUtil.parseToken(req, resp);
        if (claims != null) {
            int userId = (int) claims.get("userId");
            Connection conn = SuperConnection.getconn();
            String sql =
            "select historyId, historyRecord.createdAt, articles.articleId, title, content, articles.createdAt, username " +
            "from historyRecord " +
            "join articles on historyRecord.articleId = articles.articleId " +
            "join users on articles.authorId = users.userId " +
            "where historyRecord.userId = ? " +
            "ORDER BY historyRecord.createdAt DESC";
            PreparedStatement ps = SuperConnection.getps(conn, sql, List.of(userId));
            try {
                ResultSet rs = ps.executeQuery();
                JSONArray jsonArray = new JSONArray();
                while (rs.next()) {
                    int historyId = rs.getInt("historyId");
                    int articleId = rs.getInt("articles.articleId");
                    String title = rs.getString("title");
                    String content = rs.getString("content");
                    String author = rs.getString("username");
                    Timestamp timestamp = rs.getTimestamp("articles.createdAt");
                    Timestamp timestamp2 = rs.getTimestamp("historyRecord.createdAt");
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
                    String createTime = sdf.format(timestamp);
                    String readTime = sdf.format(timestamp2);
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("articleId",articleId).put("title",title).put("content",content)
                            .put("author",author).put("createTime",createTime);
                    JSONObject jsonObject2 = new JSONObject();
                    jsonObject2.put("article",jsonObject).put("readTime",readTime).put("historyId",historyId);
                    jsonArray.put(jsonObject2);
                }
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("state",true).put("records",jsonArray);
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
