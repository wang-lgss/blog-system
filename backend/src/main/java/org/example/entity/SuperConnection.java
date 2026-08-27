package org.example.entity;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import static java.sql.DriverManager.getConnection;

public class SuperConnection {

    public static Connection getconn() {
        Connection conn = null;
        try {
//      1.加载驱动
            Class.forName("com.mysql.jdbc.Driver");
//      2.获取连接
            String url = "jdbc:mysql://127.0.0.1:3306/myblog";
            String user = Config.get("db.username", "root");
            String pass = Config.get("db.password", "root");
            conn = getConnection(url,user,pass);
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
        return conn;
    }
    public static void close(Connection conn, PreparedStatement ps) {
        try {
            if(ps != null)
                ps.close();
            if(conn != null)
                conn.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    public static void close(Connection conn, PreparedStatement ps, ResultSet rs) {
        close(conn, ps);
        try {
            if(rs != null)
                rs.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    public static void close(Connection conn, PreparedStatement ps1,PreparedStatement ps2, ResultSet rs) {
        close(conn, ps1, rs);
        try {
            if(ps2 != null)
                ps2.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    public static void close(Connection conn) {
        try {
            if(conn != null)
                conn.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    public static void close(PreparedStatement ps) {
        try {
            if(ps != null)
                ps.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    public static void close(ResultSet rs) {
        try {
            if(rs != null)
                rs.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static PreparedStatement getps(Connection conn, String sql, List<Object> list) {
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(sql);
            for (int i = 0; i < list.size(); i++) {
                Object data = list.get(i);
                ps.setObject(i+1, data);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return ps;
    }
}
