package org.example.myblog;

import io.jsonwebtoken.Claims;
import org.example.entity.GetJsonData;
import org.example.entity.SuperConnection;
import org.example.entity.TokenUtil;
import org.example.entity.ValidationData;
import org.json.JSONObject;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@WebServlet("/PublishArticle")
public class PublishArticle extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        //设置返回数据格式
        resp.setContentType("application/json;charset=UTF-8");
        //resp.setContentType("text/html;charset=UTF-8");
        Connection conn = null;
        PreparedStatement ps = null;
        //验证token并更新token
        Claims claims = TokenUtil.parseToken(req, resp);
        if(claims != null) {
            int authorId = (int) claims.get("userId");
            //得到文章数据
            JSONObject jsonObject = new JSONObject(GetJsonData.get(req.getReader()));
            String title = jsonObject.getString("title");
            String content = jsonObject.getString("content");
            jsonObject.clear();
            ArrayList<String> errorList = ValidationData.valArticle(title, content);
            if (errorList.isEmpty()) {
                //创建数据list,该list不可增加或删除元素
                List<Object> list = Arrays.asList(authorId, title, content);
                //联系数据库添加文章数据
                conn = SuperConnection.getconn();
                String sql = "INSERT INTO articles (authorId, title, content) VALUES (?, ?, ?)";
                ps = SuperConnection.getps(conn, sql, list);
                int i = 0;
                try {
                    i = ps.executeUpdate();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
                //添加成功
                if (i == 1) {
                    jsonObject.put("state", true);
                    resp.getWriter().write(jsonObject.toString());
                    //添加失败
                } else {
                    jsonObject.put("state", false);
                    jsonObject.put("message", "数据添加失败！");
                    resp.getWriter().write(jsonObject.toString());
                }
                //关闭资源
                SuperConnection.close(conn, ps);
            } else {
                jsonObject.put("state", false);
                jsonObject.put("message", String.join("\n",errorList));
                resp.getWriter().write(jsonObject.toString());
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doGet(req, resp);
    }
}
