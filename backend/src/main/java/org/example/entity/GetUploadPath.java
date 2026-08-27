package org.example.entity;

import javax.servlet.ServletContext;
import java.io.File;

public class GetUploadPath {
    //web.xml 中上传目录的配置项名称
    private static final String UPLOAD_DIR_PARAM = "uploadDir";
    //未配置时使用的默认目录:用户主目录下的 myblog/image
    private static final String DEFAULT_UPLOAD_DIR = System.getProperty("user.home") + File.separator + "myblog" + File.separator + "image";

    public static String getUploadPath(ServletContext servletContext) {
        //优先读取 web.xml 中配置的上传目录,读取不到则使用默认目录
        String uploadDir = servletContext.getInitParameter(UPLOAD_DIR_PARAM);
        if (uploadDir == null || uploadDir.isEmpty()) {
            uploadDir = DEFAULT_UPLOAD_DIR;
        }
        return uploadDir;
    }
}
