package com.nhnacademy.jdbc.user.repository.impl;

import com.nhnacademy.jdbc.user.domain.User;
import com.nhnacademy.jdbc.user.repository.UserRepository;
import com.nhnacademy.jdbc.util.DbUtils;
import lombok.extern.slf4j.Slf4j;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

@Slf4j
public class StatementUserRepository implements UserRepository {

    @Override
    public Optional<User> findByUserIdAndUserPassword(String userId, String userPassword) {
        //todo#1 아이디, 비밀번호가 일치하는 User 조회
        String sql = "SELECT * FROM users WHERE user_id = '" + userId + "' AND user_password = '" + userPassword + "'";

        try (Connection conn = DbUtils.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                // 주의: User 클래스의 생성자 파라미터나 구조에 맞게 수정해 주세요.
                User user = new User(
                        rs.getString("user_id"),
                        rs.getString("user_name"),
                        rs.getString("user_password")
                );
                return Optional.of(user);
            }
        } catch (SQLException e) {
            log.error("findByUserIdAndUserPassword 에러", e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<User> findById(String userId) {
        //#todo#2-아이디로 User 조회
        String sql = "SELECT * FROM users WHERE user_id = '" + userId + "'";

        try (Connection conn = DbUtils.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                User user = new User(
                        rs.getString("user_id"),
                        rs.getString("user_name"),
                        rs.getString("user_password")
                );
                return Optional.of(user);
            }
        } catch (SQLException e) {
            log.error("findById 에러", e);
        }
        return Optional.empty();
    }

    @Override
    public int save(User user) {
        //todo#3- User 저장
        // Statement를 사용하므로 SQL 문자열에 값을 직접 이어 붙입니다. (SQL Injection 주의)
        String sql = String.format("INSERT INTO users (user_id, user_name, user_password) VALUES ('%s', '%s', '%s')",
                user.getUserId(), user.getUserName(), user.getUserPassword());

        try (Connection conn = DbUtils.getConnection();
             Statement stmt = conn.createStatement()) {

            // 데이터 변경(INSERT)이므로 executeUpdate()를 사용합니다. (영향받은 행의 수 반환)
            return stmt.executeUpdate(sql);

        } catch (SQLException e) {
            log.error("save 에러", e);
        }
        return 0;
    }

    @Override
    public int updateUserPasswordByUserId(String userId, String userPassword) {
        //todo#4-User 비밀번호 변경
        String sql = String.format("UPDATE users SET user_password = '%s' WHERE user_id = '%s'",
                userPassword, userId);

        try (Connection conn = DbUtils.getConnection();
             Statement stmt = conn.createStatement()) {

            return stmt.executeUpdate(sql);

        } catch (SQLException e) {
            log.error("updateUserPasswordByUserId 에러", e);
        }
        return 0;
    }

    @Override
    public int deleteByUserId(String userId) {
        //todo#5 - User 삭제
        String sql = "DELETE FROM users WHERE user_id = '" + userId + "'";

        try (Connection conn = DbUtils.getConnection();
             Statement stmt = conn.createStatement()) {

            return stmt.executeUpdate(sql);

        } catch (SQLException e) {
            log.error("deleteByUserId 에러", e);
        }
        return 0;
    }
}