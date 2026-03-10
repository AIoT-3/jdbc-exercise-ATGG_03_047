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
            //todo connection.
            connection = DriverManager.getConnection("jdbc:mysql://s4.java21.net:3306/nhn_academy_47","nhn_academy_47","([wn5DuzeGlRiy)R");

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        
        return connection;
    }

}