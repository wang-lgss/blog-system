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

@WebServlet("/ValOldEmail")
public class ValOldEmail extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        Claims claims = TokenUtil.parseToken(req, resp);
        if (claims != null) {
            JSONObject jsonObject = new JSONObject(GetJsonData.get(req.getReader()));
            String oldEmail = jsonObject.getString("email");
            jsonObject.clear();
            ArrayList<String> errors = ValidationData.valEmail(oldEmail);
            if (errors.isEmpty()) {
                int userId = (int) claims.get("userId");
                Connection conn = SuperConnection.getconn();
                String sql = "select email from users where userId = ? and email = ?";
                PreparedStatement ps = SuperConnection.getps(conn, sql, List.of(userId,oldEmail));
                ResultSet rs = null;
                try {
                    rs = ps.executeQuery();
                    if (rs.next()) {
                        HttpSession session = req.getSession();
                        session.setAttribute("aim","valOldEmail");
                        session.setAttribute("oldEmail",oldEmail);

                        boolean[] steps = {true,false,false};
                        session.setAttribute("steps",steps);

                        // 获取RequestDispatcher对象，指定要转发的目标Servlet的URL
                        RequestDispatcher dispatcher = req.getRequestDispatcher("/GetCaptcha");
                        // 转发请求到目标Servlet
                        dispatcher.forward(req, resp);
                    } else {
                        jsonObject.put("state", false).put("message", "原邮箱输入错误！");
                        resp.getWriter().write(jsonObject.toString());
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

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doGet(req, resp);
    }
}
