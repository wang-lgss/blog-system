package org.example.entity;

import org.json.JSONArray;
import org.json.JSONObject;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.List;

public class GetArticle {
    public static void load(int userId, HttpServletResponse resp) {
        Connection conn = SuperConnection.getconn();
        String sql =
        "select articleId, title, content, createdAt, username from articles " +
        "join users on articles.authorId = users.userId " +
        "where authorId = ?";
        PreparedStatement ps = SuperConnection.getps(conn, sql, List.of(userId));
        try {
            outPut(ps, resp);
        } catch (SQLException | IOException e) {
            throw new RuntimeException(e);
        } finally {
            SuperConnection.close(conn);
        }
    }


    public static void outPut(PreparedStatement ps, HttpServletResponse resp) throws SQLException, IOException {
        ResultSet rs = ps.executeQuery();
        JSONArray jsonArray = new JSONArray();
        while (rs.next()) {
            int articleId = rs.getInt("articleId");
            String title = rs.getString("title");
            String content = rs.getString("content");
            String author = rs.getString("username");
            Timestamp createdAt = rs.getTimestamp("createdAt");
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            String createTime = sdf.format(createdAt);
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("articleId",articleId);
            jsonObject.put("title",title);
            jsonObject.put("content",content);
            jsonObject.put("author",author);
            jsonObject.put("createTime",createTime);
            jsonArray.put(jsonObject);
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("state",true).put("articles",jsonArray);
        resp.getWriter().write(jsonObject.toString());
    }
}
