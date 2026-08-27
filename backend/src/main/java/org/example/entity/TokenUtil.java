package org.example.entity;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.SignatureException;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

// 工具类，用于生成和解析JWT Token
public class TokenUtil {

    // 密钥，用于签名和验证Token，从 config.properties 读取，未配置时使用默认值
    // 密钥应该在整个应用程序的生命周期中保持一致
    public static final String SECRET_KEY = Config.get("jwt.secretKey", "MyBlogMyBlogMyBlogMyBlogMyBlogMyBlogMyBlogMyBlog");

    // 生成一个适用于HS256算法的密钥（只调用一次）
//    private static byte[] generateSecretKey() {
//        return Keys.secretKeyFor(SignatureAlgorithm.HS256).getEncoded();
//    }

    public static String generateToken(int userId) {
        // 创建一个Map来存储Token的载荷数据
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId",userId);
        // 使用Jwts.builder()开始构建Token
        // 设置载荷数据
        // 设置Token的过期时间（当前时间加上3600秒，即1小时）
        // 使用HS256算法和SECRET_KEY对Token进行签名
        // 最后，调用compact()方法生成紧凑的Token字符串
        return Jwts.builder()
                .setClaims(claims)
                .setExpiration(new Date(System.currentTimeMillis() + 3600 * 1000))
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY)
                .compact();
    }

    /**
     * 解析JWT Token
     */

    public static Claims parseToken(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Claims body = null;
        try {
            body = Jwts.parser()
                    .setSigningKey(SECRET_KEY)
                    .parseClaimsJws(req.getHeader("Authorization"))
                    .getBody();
            int authorId = (int) body.get("userId");
            resp.setHeader("Authorization",TokenUtil.generateToken(authorId));
        } catch (ExpiredJwtException e) {
            String errorMsg = "令牌已过期。请获取新令牌。详细信息：" + e.getMessage();
            returnErrorMessage(401, errorMsg, resp);
        } catch (UnsupportedJwtException | MalformedJwtException e) {
            String errorMsg = "令牌格式错误。详细信息：" + e.getMessage();
            returnErrorMessage(400,errorMsg,resp);
        } catch (SignatureException e) {
            String errorMsg = "令牌签名无效，可能已被篡改。详细信息：" + e.getMessage();
            returnErrorMessage(401,errorMsg,resp);
        } catch (IllegalArgumentException e) {
            String errorMsg = "令牌为空或为null，请返回登录，详细信息：" + e.getMessage();
            returnErrorMessage(401,errorMsg,resp);
        } catch (Exception e) {
            String errorMsg = "意外错误。详细信息：" + e.getMessage();
            returnErrorMessage(500,errorMsg,resp);
        }
        return body;
    }

    private static void returnErrorMessage(int errorCode,String msg,HttpServletResponse resp) throws IOException {
//        JSONObject jsonObject = new JSONObject();
//        resp.setStatus(errorCode);
//        jsonObject.put("state",false);
//        jsonObject.put("message",msg);
//        resp.getWriter().write(jsonObject.toString());
        resp.sendError(errorCode,msg);
    }


    // 主方法，用于测试生成和解析Token的功能
//    public static void main(String[] args) {
//        String username = "admin"; // 示例用户名
//        String token = generateToken(username); // 生成Token
//        System.out.println("Generated Token: " + token); // 打印生成的Token
//
//        // 解析生成的Token，并获取载荷中的用户名
//        Claims claims = parseToken(token);
//        System.out.println("Parsed UserName: " + claims.get("username")); // 打印解析后的用户ID
//    }
}

