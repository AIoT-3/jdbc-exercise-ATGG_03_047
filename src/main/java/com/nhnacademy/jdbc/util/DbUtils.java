package com.nhnacademy.jdbc.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DbUtils {
    public DbUtils(){
        throw new IllegalStateException("Utility class");
    }

    public static Connection getConnection() {
        Connection connection = null;
        try {
            // 권장 사항: MySQL JDBC 드라이버 명시적 로드 추가
            Class.forName("com.mysql.cj.jdbc.Driver");

            //todo#0 {ip},{database},{username},{password} 설정합니다.
            connection = DriverManager.getConnection(
                    "jdbc:mysql://133.186.241.167:3306/nhn_academy_0",
                    "nhn_academy_0",
                    "1j0OTaJgkS1@$dWl"
            );
        } catch (ClassNotFoundException | SQLException e) {
            throw new RuntimeException(e);
        }

        return connection;
    }
}