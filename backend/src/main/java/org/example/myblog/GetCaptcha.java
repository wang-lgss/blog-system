package org.example.myblog;

import org.example.entity.Captcha;
import org.example.entity.SendEmail;
import org.json.JSONObject;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@WebServlet("/GetCaptcha")
public class GetCaptcha extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        String captcha = Captcha.generateCaptcha(6);
        HttpSession session = req.getSession();
        String aim = (String) session.getAttribute("aim");
        JSONObject jsonObject = new JSONObject();
        String email = null;
        if (aim == null) {
            jsonObject.put("state",false).put("message","验证码获取失败,您没有正确输入账户信息！");
            resp.getWriter().write(jsonObject.toString());
            return;
        } else if (aim.equals("register")) {
            email = (String) session.getAttribute("email");
        } else if (aim.equals("findPwd")) {
            email = (String) session.getAttribute("findEmail");
        } else if (aim.equals("valOldEmail")) {
            email = (String) session.getAttribute("oldEmail");
        } else if (aim.equals("valNewEmail")) {
            email = (String) session.getAttribute("newEmail");
        } else {
            jsonObject.put("state",false).put("message","验证码获取失败,您没有正确输入账户信息！");
            resp.getWriter().write(jsonObject.toString());
            return;
        }
        if (email == null) {
            jsonObject.put("state",false).put("message","验证码获取失败,您没有正确输入账户信息！");
            resp.getWriter().write(jsonObject.toString());
        } else {
            SendEmail.send(email,captcha);
            UUID uuid = UUID.randomUUID();
            session.setAttribute("id",uuid.toString());
            Map<String,Object> map = new HashMap<>();
            map.put("id",uuid.toString());
            map.put("captcha",captcha);
            map.put("aim",aim);
            map.put("expiration",System.currentTimeMillis() + 300 * 1000);
            try {
                String encrypt = Captcha.encrypt(map);
                jsonObject.put("state",true);
                jsonObject.put("token",encrypt);
                resp.getWriter().write(jsonObject.toString());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doGet(req, resp);
    }
}
