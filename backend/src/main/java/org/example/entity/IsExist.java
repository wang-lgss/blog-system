package org.example.entity;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class IsExist {
    public static String singleIsExist(String columnName,String data) {
        String sql = "select * from users where @ = ?";
        sql = sql.replaceAll("@",columnName);
        Connection conn = SuperConnection.getconn();
        PreparedStatement ps = SuperConnection.getps(conn, sql, List.of(data));
        try {
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                switch (columnName) {
                    case "username":
                        return "该用户名已存在";
                    case "account":
                        return "该账号已存在";
                    case "email":
                        return "该邮箱已存在";
                    default:
                        return "错误查询！";
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            SuperConnection.close(conn);
        }
        return "";
    }

    public static ArrayList<String> isExist(Map<String,Object> map) {
        ArrayList<String> errorList = new ArrayList<>();
        for(String key: map.keySet()) {
            String value = (String) map.get(key);
            String message = singleIsExist(key, value);
            if(!message.isEmpty()) {
                errorList.add(message);
            }
        }
        return errorList;
    }
}
