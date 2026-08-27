package org.example.entity;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

// 读取 classpath 下的 config.properties(随 war 打包;真实密码文件不入库,模板见 config.properties.example)
// 新环境使用:复制 config.properties.example 改名为 config.properties 并填写自己的值
public class Config {
    private static final String CONFIG_FILE = "config.properties";
    private static final Properties props = new Properties();

    static {
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            throw new RuntimeException("读取 " + CONFIG_FILE + " 失败", e);
        }
    }

    // 取配置值,不存在或为空时返回默认值
    public static String get(String key, String defaultValue) {
        String value = props.getProperty(key);
        return (value == null || value.isEmpty()) ? defaultValue : value;
    }
}
