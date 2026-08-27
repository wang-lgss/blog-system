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

@WebServlet("/LoadArticleLikeAndFav")
public class LoadArticleLikeAndFav extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        Claims claims = TokenUtil.parseToken(req, resp);
        if (claims != null) {
            int userId = (int) claims.get("userId");
            JSONObject jsonObject = new JSONObject(GetJsonData.get(req.getReader()));
            int articleId = jsonObject.getInt("articleId");
            jsonObject.clear();
            Connection conn = SuperConnection.getconn();
            String sql = "select * from userLikes where userId = ? and articleId = ?";
            String sql2 = "select * from userFavorites where userId = ? and articleId = ?";
            PreparedStatement ps = SuperConnection.getps(conn, sql, List.of(userId, articleId));
            PreparedStatement ps2 = SuperConnection.getps(conn, sql2, List.of(userId, articleId));
            ResultSet rs = null;
            ResultSet rs2 = null;
            boolean isLike = false;
            boolean isFavorite = false;
            try {
                rs = ps.executeQuery();
                if (rs.next()) {
                    isLike = true;
                }
                rs2 = ps2.executeQuery();
                if (rs2.next()) {
                    isFavorite = true;
                }
                jsonObject.put("state",true).put("isLike",isLike).put("isFavorite",isFavorite);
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
