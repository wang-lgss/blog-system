package org.example.myblog;

import io.jsonwebtoken.Claims;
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

@WebServlet("/ValOECaptcha")
public class ValOECaptcha extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        Claims claims = TokenUtil.parseToken(req, resp);
        if (claims != null) {
            HttpSession session = req.getSession();
            JSONObject jsonObject = new JSONObject();
            boolean[] steps = (boolean[]) session.getAttribute("steps");
            if (steps == null || !steps[0]) {
                jsonObject.put("state",false).put("message","请先填写原邮箱并获取验证码！");
                resp.getWriter().write(jsonObject.toString());
            } else {
                if (ValCaptcha.valCaptcha(req, resp, "valOldEmail")) {
                    steps[1] = true;
                    session.setAttribute("steps",steps);

                    jsonObject.put("state",true);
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
