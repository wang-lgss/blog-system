package org.example.entity;

import javax.servlet.annotation.WebServlet;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/UpdArticleLikeOrFav")
public class UpdArticleLikeOrFav {
    public static void update(boolean isLikeOrIsFav, String table, int userId, int articleId) throws IOException {
        Connection conn = SuperConnection.getconn();
        String sql = "";
        if (isLikeOrIsFav) {
            //对于具有唯一约束（UNIQUE CONSTRAINT）的列，可以使用 INSERT IGNORE。
            //如果插入的数据会导致唯一约束冲突，MySQL 会忽略该操作而不会引发错误。
            sql = "INSERT IGNORE " + table + " (userId,articleId) VALUES (?, ?)";
        } else {
            sql = "delete from " + table + " where userId = ? and articleId = ?";
        }
        PreparedStatement ps = SuperConnection.getps(conn, sql, List.of(userId, articleId));
        try {
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            SuperConnection.close(conn,ps);
        }
    }
}
