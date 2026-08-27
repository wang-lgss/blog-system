package org.example.myblog;

import io.jsonwebtoken.Claims;
import org.apache.tika.Tika;
import org.example.entity.GetUploadPath;
import org.example.entity.SuperConnection;
import org.example.entity.TokenUtil;
import org.json.JSONObject;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

// 使用@WebServlet注解将此类标记为一个Servlet，并指定URL路径为"/uploadImage"
// @MultipartConfig注解表明此Servlet支持文件上传
@WebServlet("/UploadImage")
//文件上传注解
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024 * 10,   // 10 MB 内存缓冲，超出写入磁盘临时目录，默认为0，表示所有文件直接写入磁盘
        maxFileSize = 1024 * 1024 * 5,        // 单个文件最大 5 MB，默认为-1，无限制，但实际受 maxRequestSize 约束
        maxRequestSize = 1024 * 1024 * 10     // 请求总大小最大 10 MB，默认为-1，无限制
        //location，指定文件写入磁盘时的临时目录。如果未设置，默认使用 Servlet 容器的临时目录
)

public class UploadImage extends HttpServlet {
    //允许的图片格式
    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList("jpg", "jpeg", "png", "gif");
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        Claims claims = TokenUtil.parseToken(req, resp);
        if (claims != null) {
            int userId = (int) claims.get("userId");
            //获取上传文件，image为文件字段名，不是文件名
            Part filepart = req.getPart("image");
            //使用 Tika 检测类型
            Tika tika = new Tika();
            //返回文件的 MIME 类型，如image/jpeg
            String detectedType = tika.detect(filepart.getInputStream());
            //截取文件类型
            String fileExtension = detectedType.substring(detectedType.lastIndexOf("/") + 1);
            JSONObject jsonObject = new JSONObject();
            //判断文件类型是否在允许范围内
            if (ALLOWED_EXTENSIONS.contains(fileExtension)) {
                //获取上传目录路径
                String uploadPath = GetUploadPath.getUploadPath(getServletContext());
                //如果上传目录不存在，则报错
                File uploadDir = new File(uploadPath);
                if (!uploadDir.exists()) {
                    System.out.println("上传目录不存在！");
                    jsonObject.put("state",false).put("message","异常错误，上传失败！");
                    resp.getWriter().write(jsonObject.toString());
                    return;
                }

                //删除旧头像
                Connection conn = SuperConnection.getconn();
                String selectSql = "select image from users where userId = ?";
                PreparedStatement selectPs = SuperConnection.getps(conn, selectSql, List.of(userId));
                try {
                    ResultSet rs = selectPs.executeQuery();
                    if (rs.next()) {
                        String imageName = rs.getString("image");
                        //如果旧头像为默认头像则不删除
                        if (!imageName.equals("001.png")) {
                            File imageFile = new File(uploadPath,imageName);
                            if (!imageFile.delete()) {
                                jsonObject.put("state",false).put("message","删除失败！");
                                resp.getWriter().write(jsonObject.toString());
                                return;
                            }
                        }
                    } else {
                        jsonObject.put("state",false).put("message","查询失败！");
                        resp.getWriter().write(jsonObject.toString());
                        return;
                    }
                    //写入新头像
                    //生成随机文件名并拼接文件后缀
                    String fileName = UUID.randomUUID() + "." + fileExtension;
                    //写入文件到上传目录路径
                    filepart.write(uploadPath + File.separator + fileName);
                    //保存文件名到数据库
                    String updateSql = "update users set image = ? where userId = ?";
                    PreparedStatement updatePs = SuperConnection.getps(conn, updateSql, List.of(fileName, userId));
                    System.out.println("detectedType:" + detectedType + "\n" + "fileExtension:" + fileExtension);
                    updatePs.executeUpdate();
                    //返回成功信息
                    jsonObject.put("state",true);
                    resp.getWriter().write(jsonObject.toString());
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                } finally {
                    SuperConnection.close(conn);
                }
            } else {
                //返回错误信息
                jsonObject.put("state",false).put("message","上传图片格式只能为jpg,jpeg,png,gif！");
                resp.getWriter().write(jsonObject.toString());
            }
        }
    }
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doGet(req, resp);
    }
}
