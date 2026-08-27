package org.example.myblog;

import org.example.entity.GetJsonData;
import org.example.entity.IsExist;
import org.example.entity.ValidationData;
import org.json.JSONObject;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/ValRegister")
public class ValRegister extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession();
//      session.setAttribute("username",user);
//      Cookie cookie = new Cookie("JSESSIONID",session.getId());
//      cookie.setMaxAge(60*30);
//      resp.addCookie(cookie);
        JSONObject jsonObject = new JSONObject(GetJsonData.get(req.getReader()));
        String username = jsonObject.getString("username");
        String account = jsonObject.getString("account");
        String password = jsonObject.getString("password");
        String email = jsonObject.getString("email");
        jsonObject.clear();
        ArrayList<String> errorList = ValidationData.valAll(username, account, password, email);
        if (errorList.isEmpty()) {
            Map<String,Object> map = new HashMap<>();
            map.put("username",username);
            map.put("account",account);
            map.put("password",password);
            map.put("email",email);
            errorList = IsExist.isExist(map);
            if(!errorList.isEmpty()) {
                jsonObject.put("state",false);
                jsonObject.put("message",String.join("\n",errorList));
                resp.getWriter().write(jsonObject.toString());
            } else {
                session.setAttribute("username",username);
                session.setAttribute("account",account);
                session.setAttribute("password",password);
                session.setAttribute("email",email);
                session.setAttribute("aim","register");
                jsonObject.put("state", true);
                resp.getWriter().write(jsonObject.toString());
            }
        } else {
            jsonObject.put("state",false).put("message",String.join("\n",errorList));
            resp.getWriter().write(jsonObject.toString());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doGet(req, resp);
    }
}
