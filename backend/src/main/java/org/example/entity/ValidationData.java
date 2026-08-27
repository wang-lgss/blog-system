package org.example.entity;

import java.util.ArrayList;

public class ValidationData {
    // 正则表达式，匹配只包含大小写字母、数字以及点号的字符串
    private static final String VALID_USERNAME_REGEX = "^[a-zA-Z0-9_]+$";
    private static final String VALID_ACCOUNT_REGEX = "^[0-9]+$";
    private static final String VALID_PASSWORD_REGEX = "^[a-zA-Z0-9.]+$";
    private static final String VALID_EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";

    public static ArrayList<String> valUsername(String username) {
        ArrayList<String> errorList = new ArrayList<>();
        if (username.isEmpty()) {
            errorList.add("用户名不能为空！");
            return errorList;
        }
        if (!username.matches(VALID_USERNAME_REGEX)) {
            errorList.add("用户名不能为大小写字母、数字、下划线以外的任何字符！");
        }
        if (username.length() < 4) {
            errorList.add("用户名过短！");
        }
        if (username.length() > 20) {
            errorList.add("用户名过长！");
        }
        return errorList;
    }
    public static ArrayList<String> valAccount(String account) {
        ArrayList<String> errorList = new ArrayList<>();
        if (account.isEmpty()) {
            errorList.add("账号不能为空！");
            return errorList;
        }
        if (!account.matches(VALID_ACCOUNT_REGEX)) {
            errorList.add("账号不能为数字以外的任何字符！");
        }
        if (account.length() < 6) {
            errorList.add("账号过短！");
        }
        if (account.length() > 20) {
            errorList.add("账号过长！");
        }
        return errorList;
    }
    public static ArrayList<String> valPassword(String password) {
        ArrayList<String> errorList = new ArrayList<>();
        if (password.isEmpty()) {
            errorList.add("密码不能为空！");
            return errorList;
        }
        if (!password.matches(VALID_PASSWORD_REGEX)) {
            errorList.add("密码不能为大小写字母、数字、点号以外的任何字符！");
        }
        if (password.length() < 6) {
            errorList.add("密码过短！");
        }
        if (password.length() > 30) {
            errorList.add("密码过长！");
        }
        return errorList;
    }
    public static ArrayList<String> valEmail(String email) {
        ArrayList<String> errorList = new ArrayList<>();
        if (email.isEmpty()) {
            errorList.add("邮箱不能为空！");
            return errorList;
        }
        if (!email.matches(VALID_EMAIL_REGEX)) {
            errorList.add("邮箱格式错误！");
        }
        return errorList;
    }
    public static ArrayList<String> valAll(String username,String account,String password,String email) {
        ArrayList<String> errorList = valUsername(username);
        ArrayList<String> errorList2 = valAccount(account);
        ArrayList<String> errorList3 = valPassword(password);
        ArrayList<String> errorList4 = valEmail(email);
        errorList.addAll(errorList2);
        errorList.addAll(errorList3);
        errorList.addAll(errorList4);
        return errorList;
    }
    public static ArrayList<String> valArticle(String title,String content) {
        ArrayList<String> errorList = new ArrayList<>();
        title = title.trim();
        content = content.trim();
        if(title.isEmpty()) {
            errorList.add("标题不能为空！");
        }
        if(title.length() > 24) {
            errorList.add("标题过长");
        }
        if(content.isEmpty()) {
            errorList.add("内容不能为空！");
        }
        return errorList;
    }
}
