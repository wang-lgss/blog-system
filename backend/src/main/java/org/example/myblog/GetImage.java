package org.example.myblog;

import org.example.entity.GetUploadPath;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

@WebServlet("/image/*")
public class GetImage extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String url = req.getRequestURI();
        String fileName = url.substring(url.lastIndexOf('/') + 1);
        File imageFile = new File(GetUploadPath.getUploadPath(getServletContext()),fileName);
        try (FileInputStream imageStream = new FileInputStream(imageFile)) {
            byte[] buffer = new byte[4096];
            int i = 0;
            while ((i = imageStream.read(buffer)) != -1) {
                resp.getOutputStream().write(buffer, 0, i);
            }
        } catch (IOException e) {
            // 处理IO异常
            resp.sendError(500, "Server error");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doGet(req, resp);
    }
}