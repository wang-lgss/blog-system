package org.example.myblog;

import io.jsonwebtoken.Claims;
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

@WebServlet("/CleanHistoryRecord")
public class CleanHistoryRecord extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        Claims claims = TokenUtil.parseToken(req, resp);
        if (claims != null) {
            int userId = (int) claims.get("userId");
            Connection conn = SuperConnection.getconn();
            String sql = "delete from historyRecord where userId = ?";
            PreparedStatement ps = SuperConnection.getps(conn, sql, List.of(userId));
            try {
                ps.executeUpdate();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            } finally {
                SuperConnection.close(conn);
            }
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("state",true);
            resp.getWriter().write(jsonObject.toString());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doGet(req, resp);
    }
}
