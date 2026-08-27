package org.example.myblog;

import org.example.entity.GetJsonData;
import org.example.entity.SuperConnection;
import org.example.entity.TokenUtil;
import org.json.JSONObject;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

@WebServlet("/Login")
public class Login extends HttpServlet{
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        //设置返回数据格式
        resp.setContentType("application/json;charset=UTF-8");
        //得到用户输入信息
        JSONObject jsonObject = new JSONObject(GetJsonData.get(req.getReader()));
        String authInput = jsonObject.getString("authInput");
        String password = jsonObject.getString("password");
        jsonObject.clear();
        if (authInput.isEmpty() || password.isEmpty()) {
            jsonObject.put("state",false);
            jsonObject.put("message","账号或密码不能为空！");
            resp.getWriter().write(jsonObject.toString());
        } else {
            //方法一
            //List<String> list = new ArrayList<>();
            //Collections.addAll(list, "apple", "banana", "orange");

            //方法二，不可增加或删除元素
            List<Object> list = Arrays.asList(authInput,password);

            //打印用户输入的账号和密码
            System.out.println("@" + authInput + "@" + password);

            //构造sql并执行
            PreparedStatement ps = null;
            ResultSet rs = null;
            String sql = "select * from users where account=? and password=?";
            Connection conn = SuperConnection.getconn();
            try {
                ps = SuperConnection.getps(conn, sql, list);
                rs = ps.executeQuery();

                //验证是否查询到数据，查到即代表账号信息正确
                if(rs.next()){
                    //获取用户名和用户ID构造token，并将token添加到响应头中
                    int userId = rs.getInt("userId");
                    String token = TokenUtil.generateToken(userId);
                    resp.setHeader("Authorization",token);
                    //返回状态信息和用户名，状态信息用于登录，用户名储存到前端备用
                    jsonObject.put("state",true);
                    resp.getWriter().write(jsonObject.toString());
                } else {
                    //没有查询到，代表账号信息有误，返回错误信息
                    jsonObject.put("state",false);
                    jsonObject.put("message","账号或密码错误！");
                    resp.getWriter().write(jsonObject.toString());
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            } finally {
                SuperConnection.close(conn, ps, rs);
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doGet(req, resp);
    }
}
