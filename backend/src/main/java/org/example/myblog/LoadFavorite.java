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
import java.util.List;

@WebServlet("/LoadFavorite")
public class LoadFavorite extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        Claims claims = TokenUtil.parseToken(req, resp);
        if (claims != null) {
            int userId = (int) claims.get("userId");
            Connection conn = SuperConnection.getconn();
            String sql =
                    "select * from userFavorites " +
                    "join articles on userFavorites.articleId = articles.articleId " +
                    "join users on articles.authorId = users.userId " +
                    "where userFavorites.userId = ?";
            PreparedStatement ps = SuperConnection.getps(conn, sql, List.of(userId));
            try {
                GetArticle.outPut(ps, resp);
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
