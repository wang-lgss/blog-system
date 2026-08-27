package org.example.myblog;

import org.example.entity.GetJsonData;
import org.example.entity.SuperConnection;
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
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

@WebServlet("/ValFindPwd")
public class ValFindPwd extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        JSONObject jsonObject = new JSONObject(GetJsonData.get(req.getReader()));
        String authInput = jsonObject.getString("authInput");
        String email = jsonObject.getString("email");
        jsonObject.clear();
        if (authInput.isEmpty() || email.isEmpty()) {
            jsonObject.put("state",false);
            jsonObject.put("message","账号或邮箱不能为空！");
            resp.getWriter().write(jsonObject.toString());
        } else {
            Connection conn = SuperConnection.getconn();
            String sql = "select * from users where account = ? and email = ?";
            List<Object> list = Arrays.asList(authInput,email);
            PreparedStatement ps = SuperConnection.getps(conn, sql, list);
            ResultSet rs = null;
            try {
                rs = ps.executeQuery();
                if (rs.next()) {
                    HttpSession session = req.getSession();
                    session.setAttribute("findAccount",authInput);
                    session.setAttribute("findEmail",email);
                    session.setAttribute("aim","findPwd");
                    jsonObject.put("state",true);
                    resp.getWriter().write(jsonObject.toString());
                } else {
                    jsonObject.put("state",false);
                    jsonObject.put("message","未查询到该账号信息，您提供的信息有误！");
                    resp.getWriter().write(jsonObject.toString());
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            } finally {
                SuperConnection.close(conn,ps,rs);
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doGet(req, resp);
    }
}
