package org.example.myblog;

import org.example.entity.SuperConnection;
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
import java.util.Arrays;
import java.util.List;

@WebServlet("/Register")
public class Register extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        JSONObject jsonObject = new JSONObject();
        if (ValCaptcha.valCaptcha(req, resp, "register")) {
            HttpSession session = req.getSession();
            String username = (String) session.getAttribute("username");
            String account = (String) session.getAttribute("account");
            String password = (String) session.getAttribute("password");
            String email = (String) session.getAttribute("email");
            session.invalidate();
            List<Object> list = Arrays.asList(username,account,password,email,"001.png");
            String sql = "INSERT INTO users (username, account, password, email, image) VALUES (?, ?, ?, ?, ?)";
            Connection conn = SuperConnection.getconn();
            PreparedStatement ps = SuperConnection.getps(conn, sql, list);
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
                jsonObject.put("message","注册失败！");
                resp.getWriter().write(jsonObject.toString());
            }
            SuperConnection.close(conn,ps);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doGet(req, resp);
    }
}
