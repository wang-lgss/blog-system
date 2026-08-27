package org.example.entity;

import org.json.JSONObject;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Date;
import java.util.Objects;

public class ValCaptcha {
    public static boolean valCaptcha(HttpServletRequest req, HttpServletResponse resp, String realAim) throws IOException {
        JSONObject jsonObject = new JSONObject(GetJsonData.get(req.getReader()));
        String token = jsonObject.optString("token","");
        String inputCaptcha = jsonObject.getString("inputCaptcha");
        jsonObject.clear();
        JSONObject decrypt = null;
        try {
            decrypt = Captcha.decrypt(token);
        } catch (Exception e) {
            jsonObject.put("state",false).put("message","您还没有获取验证码！");
            resp.getWriter().write(jsonObject.toString());
            return false;
        }
        if (inputCaptcha.isEmpty()) {
            jsonObject.put("state",false).put("message","验证码不能为空！");
            resp.getWriter().write(jsonObject.toString());
        } else {
            String captchaId = decrypt.getString("id");
            String captcha = decrypt.getString("captcha");
            String captchaAim = decrypt.getString("aim");
            HttpSession session = req.getSession();
            String sessionId = (String) session.getAttribute("id");
            if (captcha.equals(inputCaptcha) && captchaAim.equals(realAim) && Objects.equals(captchaId, sessionId)) {
                Long timestamp = decrypt.getLong("expiration");
                Date expiration = new Date(timestamp);
                Date nowTime = new Date();
                if (nowTime.before(expiration)) {
                    return true;
                } else {
                    jsonObject.put("state",false).put("message","验证码过期！");
                    resp.getWriter().write(jsonObject.toString());
                }
            } else {
                jsonObject.put("state",false).put("message","验证码错误！");
                resp.getWriter().write(jsonObject.toString());
            }
        }
        return false;
    }

    public static boolean valCaptcha(String token, String inputCaptcha, String sessionId, HttpServletResponse resp, String realAim) throws IOException {
        JSONObject jsonObject = new JSONObject();
        JSONObject decrypt = null;
        try {
            decrypt = Captcha.decrypt(token);
        } catch (Exception e) {
            jsonObject.put("state",false).put("message","您还没有获取验证码！");
            resp.getWriter().write(jsonObject.toString());
            return false;
        }
        if (inputCaptcha.isEmpty()) {
            jsonObject.put("state",false).put("message","验证码不能为空！");
            resp.getWriter().write(jsonObject.toString());
        } else {
            String captchaId = decrypt.getString("id");
            String captcha = decrypt.getString("captcha");
            String captchaAim = decrypt.getString("aim");
            if (captcha.equals(inputCaptcha) && captchaAim.equals(realAim) && Objects.equals(captchaId, sessionId)) {
                Long timestamp = decrypt.getLong("expiration");
                Date expiration = new Date(timestamp);
                Date nowTime = new Date();
                if (nowTime.before(expiration)) {
                    return true;
                } else {
                    jsonObject.put("state",false).put("message","验证码过期！");
                    resp.getWriter().write(jsonObject.toString());
                }
            } else {
                jsonObject.put("state",false).put("message","验证码错误！");
                resp.getWriter().write(jsonObject.toString());
            }
        }
        return false;
    }
}
