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

@WebServlet("/UpdateHistoryRecord")
public class UpdateHistoryRecord extends HttpServlet {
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
            String deleteSql = "DELETE FROM historyRecord WHERE userId = ? AND articleId = ?";
            PreparedStatement deletePs = SuperConnection.getps(conn, deleteSql, List.of(userId, articleId));
            try {
                deletePs.executeUpdate();

                String countSql = "SELECT COUNT(*) FROM historyRecord WHERE userId = ?";
                PreparedStatement countPs = SuperConnection.getps(conn, countSql, List.of(userId));
                ResultSet countRs = countPs.executeQuery();
                countRs.next();
                int count = countRs.getInt(1);
                if (count < 10) {
                    String insertSql = "INSERT INTO historyRecord (userId, articleId) VALUES (?, ?)";
                    PreparedStatement insertPs = SuperConnection.getps(conn, insertSql, List.of(userId, articleId));
                    insertPs.executeUpdate();
                } else {
                    String updateSql = "UPDATE historyRecord SET articleId = ?, createdAt = NOW() " +
                            "WHERE userId = ? ORDER BY createdAt ASC LIMIT 1";
                    PreparedStatement updatePs = SuperConnection.getps(conn, updateSql, List.of(articleId));
                    updatePs.executeUpdate();
                }
                jsonObject.put("state",true);
                resp.getWriter().write(jsonObject.toString());
            } catch (SQLException e) {
                jsonObject.put("state",false).put("message","异常错误！");
                resp.getWriter().write(jsonObject.toString());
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
