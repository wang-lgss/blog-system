package org.example.myblog;

import io.jsonwebtoken.Claims;
import org.example.entity.SuperConnection;
import org.example.entity.TokenUtil;
import org.example.entity.ValCaptcha;
import org.json.JSONObject;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/ValNECaptcha")
public class ValNECaptcha extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        Claims claims = TokenUtil.parseToken(req, resp);
        if (claims != null) {
            HttpSession session = req.getSession();
            JSONObject jsonObject = new JSONObject();
            boolean[] steps = (boolean[]) session.getAttribute("steps");
            if (steps == null || !steps[0] || !steps[1]) {
                jsonObject.put("state", false).put("message", "请先进行原邮箱验证！");
                resp.getWriter().write(jsonObject.toString());
            } else if (!steps[2]) {
                jsonObject.put("state", false).put("message", "请先填写新邮箱并获取验证码！");
                resp.getWriter().write(jsonObject.toString());
            } else {
                if (ValCaptcha.valCaptcha(req, resp, "valNewEmail")) {
                    int userId = (int) claims.get("userId");
                    Connection conn = SuperConnection.getconn();
                    String sql = "update users set email = ? where userId = ? and email = ?";
                    String newEmail = (String) session.getAttribute("newEmail");
                    String oldEmail = (String) session.getAttribute("oldEmail");
                    session.invalidate();
                    PreparedStatement ps = SuperConnection.getps(conn, sql, List.of(newEmail, userId, oldEmail));
                    try {
                        int i = ps.executeUpdate();
                        if (i == 1) {
                            jsonObject.put("state",true);
                            resp.getWriter().write(jsonObject.toString());
                        } else {
                            jsonObject.put("state",false).put("message","修改失败！");
                            resp.getWriter().write(jsonObject.toString());
                        }
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    } finally {
                        SuperConnection.close(conn,ps);
                    }
                }
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doGet(req, resp);
    }
}
