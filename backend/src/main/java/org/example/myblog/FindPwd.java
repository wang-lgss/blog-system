package org.example.myblog;

import org.example.entity.GetJsonData;
import org.example.entity.SuperConnection;
import org.example.entity.ValCaptcha;
import org.example.entity.ValidationData;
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
import java.util.ArrayList;
import java.util.Arrays;

@WebServlet("/FindPwd")
public class FindPwd extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        JSONObject jsonObject = new JSONObject(GetJsonData.get(req.getReader()));
        String token = jsonObject.optString("token", "");
        String inputCaptcha = jsonObject.getString("inputCaptcha");
        String newPwd = jsonObject.getString("newPwd");
        jsonObject.clear();
        HttpSession session = req.getSession();
        String sessionId = (String) session.getAttribute("id");
        if (ValCaptcha.valCaptcha(token, inputCaptcha, sessionId, resp, "findPwd")) {
            ArrayList<String> errors = ValidationData.valPassword(newPwd);
            if (errors.isEmpty()) {
                Connection conn = SuperConnection.getconn();
                String findEmail = (String) session.getAttribute("findEmail");
                String findAccount = (String) session.getAttribute("findAccount");
                session.invalidate();
                String sql = "update users set password = ? where email = ? and account = ?";
                PreparedStatement ps = SuperConnection.getps(conn,sql, Arrays.asList(newPwd,findEmail,findAccount));
                int i = 0;
                try {
                    i = ps.executeUpdate();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
                if (i == 1) {
                    jsonObject.put("state",true);
                    resp.getWriter().write(jsonObject.toString());
                } else {
                    jsonObject.put("state",false);
                    jsonObject.put("message","密码修改失败！");
                    resp.getWriter().write(jsonObject.toString());
                }
                SuperConnection.close(conn,ps);
            } else {
                String errorsStr = String.join("\n", errors);
                jsonObject.put("state",false);
                jsonObject.put("message",errorsStr);
                resp.getWriter().write(jsonObject.toString());
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doGet(req, resp);
    }
}
