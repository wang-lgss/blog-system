package org.example.myblog;

import io.jsonwebtoken.Claims;
import org.example.entity.GetArticle;
import org.example.entity.SuperConnection;
import org.example.entity.TokenUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/LoadArticle")
public class LoadArticle extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        //设置返回数据格式
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        //校验并更新token
        Claims claims = TokenUtil.parseToken(req, resp);
        if (claims != null) {
            String articleIdStr = req.getParameter("articleId");
            int articleId = Integer.parseInt(articleIdStr);
            String sql =
            "SELECT articleId, title, content, createdAt, username " +
            "FROM articles " +
            "JOIN users ON articles.authorId = users.userId " +
            "where articleId = ?";
            Connection conn = SuperConnection.getconn();
            PreparedStatement ps = SuperConnection.getps(conn, sql, List.of(articleId));
            try {
                GetArticle.outPut(ps,resp);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            } finally {
                SuperConnection.close(conn);
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        //设置返回数据格式
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        //校验并更新token
        Claims claims = TokenUtil.parseToken(req, resp);
        if (claims != null) {
            String sql =
            "SELECT articles.articleId, articles.title, articles.content, articles.createdAt, users.username " +
            "FROM articles " +
            "JOIN users ON articles.authorId = users.userId " +
            "ORDER BY articles.createdAt DESC";
            Connection conn = SuperConnection.getconn();
            PreparedStatement ps = SuperConnection.getps(conn, sql, new ArrayList<>());
            try {
                GetArticle.outPut(ps,resp);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            } finally {
                SuperConnection.close(conn);
            }
        }
    }
}
