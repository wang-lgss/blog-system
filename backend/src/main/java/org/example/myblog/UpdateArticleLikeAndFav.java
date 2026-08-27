package org.example.myblog;

import io.jsonwebtoken.Claims;
import org.example.entity.GetJsonData;
import org.example.entity.TokenUtil;
import org.example.entity.UpdArticleLikeOrFav;
import org.json.JSONObject;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/UpdateArticleLikeAndFav")
public class UpdateArticleLikeAndFav extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        Claims claims = TokenUtil.parseToken(req, resp);
        if (claims != null) {
            int userId = (int) claims.get("userId");
            JSONObject jsonObject = new JSONObject(GetJsonData.get(req.getReader()));
            int articleId = jsonObject.getInt("articleId");
            boolean isLike = jsonObject.getBoolean("isLike");
            boolean isFavorite = jsonObject.getBoolean("isFavorite");
            jsonObject.clear();
            UpdArticleLikeOrFav.update(isLike,"userLikes",userId,articleId);
            UpdArticleLikeOrFav.update(isFavorite,"userFavorites",userId,articleId);
            jsonObject.put("state",true);
            resp.getWriter().write(jsonObject.toString());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doGet(req, resp);
    }
}
