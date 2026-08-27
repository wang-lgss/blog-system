package org.example.myblog;

import io.jsonwebtoken.Claims;
import org.example.entity.GetJsonData;
import org.example.entity.SuperConnection;
import org.example.entity.TokenUtil;
import org.example.entity.ValidationData;
import org.json.JSONObject;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/ValNewEmail")
public class ValNewEmail extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        Claims claims = TokenUtil.parseToken(req, resp);
        if (claims != null) {
            HttpSession session = req.getSession();
            boolean[] steps = (boolean[]) session.getAttribute("steps");
            if (steps == null || !steps[0] || !steps[1]) {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("state",false).put("message","请先进行原邮箱验证！");
                resp.getWriter().write(jsonObject.toString());
            } else {
                JSONObject jsonObject = new JSONObject(GetJsonData.get(req.getReader()));
                String newEmail = jsonObject.getString("email");
                jsonObject.clear();
                ArrayList<String> errors = ValidationData.valEmail(newEmail);
                if (errors.isEmpty()) {
                    Connection conn = SuperConnection.getconn();
                    String sql = "select * from users where email = ?";
                    PreparedStatement ps = SuperConnection.getps(conn, sql, List.of(newEmail));
                    ResultSet rs = null;
                    try {
                        rs = ps.executeQuery();
                        if (rs.next()) {
                            jsonObject.put("state", false).put("message", "该邮箱已存在！");
                            resp.getWriter().write(jsonObject.toString());
                        } else {
                            session.setAttribute("aim", "valNewEmail");
                            session.setAttribute("newEmail", newEmail);

                            steps[2] = true;
                            session.setAttribute("steps", steps);

                            // 获取RequestDispatcher对象，指定要转发的目标Servlet的URL
                            RequestDispatcher dispatcher = req.getRequestDispatcher("/GetCaptcha");
                            // 转发请求到目标Servlet
                            dispatcher.forward(req, resp);
                        }
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    } finally {
                        SuperConnection.close(conn, ps, rs);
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
