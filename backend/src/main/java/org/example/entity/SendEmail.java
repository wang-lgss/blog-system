package org.example.entity;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.Properties;

public class SendEmail {

    public static void send(String to,String captcha) {
        // 收件人的电子邮箱地址 String to
        // 发件人的电子邮箱地址（QQ邮箱），从 config.properties 读取
        String from = Config.get("mail.account", "");
        // QQ邮箱的用户名，通常是你的邮箱地址
        final String username = from;
        // QQ邮箱的SMTP授权码，不是登录QQ的密码，需要在QQ邮箱设置中开启SMTP服务并获取
        final String password = Config.get("mail.authCode", "");
        // 未配置邮箱时给出明确提示
        if (from.isEmpty() || password.isEmpty()) {
            throw new IllegalStateException("邮箱未配置:请在 config.properties 中设置 mail.account 和 mail.authCode");
        }

        // QQ邮箱的SMTP服务器地址
        String host = "smtp.qq.com";

        // 获取系统属性对象，用于配置邮件服务器的信息
        Properties properties = System.getProperties();

        // 设置邮件服务器的相关属性
        // 设置SMTP服务器地址
        properties.setProperty("mail.smtp.host", host);
        // 设置SMTP服务器端口，QQ邮箱的SMTP服务器在465端口上支持SSL加密连接
        properties.setProperty("mail.smtp.port", "465");
        // 设置需要验证用户身份
        properties.setProperty("mail.smtp.auth", "true");
        // 设置启用SSL加密
        properties.setProperty("mail.smtp.ssl.enable", "true");

        // 使用配置好的属性创建Session对象，用于发送邮件
        // 这里传入了一个Authenticator对象，用于处理SMTP服务器的身份验证
        Session session = Session.getDefaultInstance(properties,
                new javax.mail.Authenticator() {
                    // 重写getPasswordAuthentication方法，返回用户名和密码用于身份验证
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(username, password);
                    }
                });

        try {
            // 创建一个MimeMessage对象，用于构建邮件内容
            MimeMessage message = new MimeMessage(session);

            // 设置邮件的发件人地址
            message.setFrom(new InternetAddress(from));

            // 设置邮件的收件人地址
            message.addRecipient(Message.RecipientType.TO, new InternetAddress(to));

            // 设置邮件的主题
            message.setSubject("MyBlog");

            // 设置邮件的正文内容
            message.setText("验证码：" + captcha + "，用于注册账号，有效期5分钟，请勿泄露");

            // 使用Transport类的send方法发送邮件
            Transport.send(message);
            // 输出成功信息
            System.out.println("邮件发送成功....");

        } catch (MessagingException mex) {
            // 捕获并处理MessagingException异常，通常是由于邮件发送过程中出现问题导致的
            mex.printStackTrace();
        }
    }
}