package org.example.myblog;

import io.jsonwebtoken.Claims;
import org.example.entity.GetJsonData;
import org.example.entity.GetArticle;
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

@WebServlet("/SearchArticles")
public class SearchArticles extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        Claims claims = TokenUtil.parseToken(req, resp);
        if (claims != null) {
            JSONObject jsonObject = new JSONObject(GetJsonData.get(req.getReader()));
            String searchContent = jsonObject.getString("searchContent").trim();
            jsonObject.clear();
            if (searchContent.isEmpty()) {
                jsonObject.put("state",false).put("message","搜索内容不能为空！");
                resp.getWriter().write(jsonObject.toString());
            } else {
                searchContent = "%" + searchContent + "%";
                Connection conn = SuperConnection.getconn();
                String sql = "SELECT articleId, title, content, articles.createdAt, username " +
                        "FROM articles " +
                        "JOIN users ON articles.authorId = users.userId " +
                        "WHERE title LIKE ? OR content LIKE ? " +
                        "ORDER BY articles.createdAt DESC";
                PreparedStatement ps = SuperConnection.getps(conn, sql, List.of(searchContent, searchContent));
                try {
                    GetArticle.outPut(ps, resp);
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doGet(req, resp);
    }
}
