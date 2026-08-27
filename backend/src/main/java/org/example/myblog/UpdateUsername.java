package org.example.myblog;

import io.jsonwebtoken.Claims;
import org.example.entity.*;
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

@WebServlet("/UpdateUsername")
public class UpdateUsername extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        Claims claims = TokenUtil.parseToken(req, resp);
        if (claims != null) {
            JSONObject jsonObject = new JSONObject(GetJsonData.get(req.getReader()));
            String username = jsonObject.getString("username");
            jsonObject.clear();
            ArrayList<String> errors = ValidationData.valUsername(username);
            if (errors.isEmpty()) {
                int userId = (int) claims.get("userId");
                Connection conn = SuperConnection.getconn();
                String sql = "select username from users where userId = ?";
                PreparedStatement ps = SuperConnection.getps(conn, sql, List.of(userId));
                ResultSet rs = null;
                String oldUsername = null;
                try {
                    rs = ps.executeQuery();
                    if (rs.next()) {
                        oldUsername = rs.getString("username");
                    } else {
                        jsonObject.put("state",false).put("message","用户名查询失败！");
                        resp.getWriter().write(jsonObject.toString());
                    }
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
                if (username.equals(oldUsername)) {
                    jsonObject.put("state",false).put("message","新用户名与原用户名相同！");
                    resp.getWriter().write(jsonObject.toString());
                } else {
                    String isExist = IsExist.singleIsExist("username", username);
                    if (isExist.isEmpty()) {

                        String sql2 = "update users set username = ? where userId = ?";
                        PreparedStatement ps2 = SuperConnection.getps(conn, sql2, List.of(username, userId));
                        try {
                            int i = ps2.executeUpdate();
                            if (i == 1) {
                                jsonObject.put("state",true).put("username",username);
                                resp.getWriter().write(jsonObject.toString());
                            } else {
                                jsonObject.put("state",false).put("message","用户名修改失败！");
                                resp.getWriter().write(jsonObject.toString());
                            }
                        } catch (SQLException e) {
                            throw new RuntimeException(e);
                        } finally {
                            SuperConnection.close(conn,ps,ps2,rs);
                        }
                    } else {
                        jsonObject.put("state",false).put("message",isExist);
                        resp.getWriter().write(jsonObject.toString());
                    }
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
