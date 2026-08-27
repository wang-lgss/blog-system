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

@WebServlet("/UpdatePwd")
public class UpdatePwd extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        Claims claims = TokenUtil.parseToken(req, resp);
        if (claims != null) {
            JSONObject jsonObject = new JSONObject(GetJsonData.get(req.getReader()));
            String oldPwd = jsonObject.getString("oldPwd");
            String newPwd = jsonObject.getString("newPwd");
            jsonObject.clear();
            if (oldPwd.isEmpty() || newPwd.isEmpty()) {
                jsonObject.put("state",false).put("message","密码输入不能为空！");
                resp.getWriter().write(jsonObject.toString());
            } else {
                ArrayList<String> errors = ValidationData.valPassword(newPwd);
                if (errors.isEmpty()) {
                    int userId = (int) claims.get("userId");
                    Connection conn = SuperConnection.getconn();
                    String sql = "select password from users where userId = ?";
                    PreparedStatement ps = SuperConnection.getps(conn, sql, List.of(userId));
                    ResultSet rs = null;
                    PreparedStatement ps2 = null;
                    try {
                        rs = ps.executeQuery();
                        if (rs.next()) {
                            String password = rs.getString("password");
                            if (password.equals(oldPwd)) {
                                String sql2 = "update users set password = ? where userId = ?";
                                ps2 = SuperConnection.getps(conn, sql2, List.of(newPwd, userId));
                                int i = ps2.executeUpdate();
                                if (i == 1) {
                                    jsonObject.put("state", true);
                                    resp.getWriter().write(jsonObject.toString());
                                } else {
                                    jsonObject.put("state", false).put("message", "更新失败！");
                                    resp.getWriter().write(jsonObject.toString());
                                }
                            } else {
                                jsonObject.put("state", false).put("message", "旧密码错误！");
                                resp.getWriter().write(jsonObject.toString());
                            }
                        } else {
                            jsonObject.put("state", false).put("message", "查询失败！");
                            resp.getWriter().write(jsonObject.toString());
                        }
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    } finally {
                        SuperConnection.close(conn, ps, ps2, rs);
                    }

                } else {
                    jsonObject.put("state",false).put("message",String.join("\n",errors));
                    resp.getWriter().write(jsonObject.toString());
                }
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doGet(req, resp);
    }
}
