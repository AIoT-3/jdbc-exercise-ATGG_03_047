package com.nhnacademy.jdbc.user.repository.impl;

import com.nhnacademy.jdbc.user.domain.User;
import com.nhnacademy.jdbc.user.repository.UserRepository;
import com.nhnacademy.jdbc.util.DbUtils;
import lombok.extern.slf4j.Slf4j;

import java.sql.*;
import java.util.Optional;

@Slf4j
public class PreparedStatementUserRepository implements UserRepository {

    @Override
    public Optional<User> findByUserIdAndUserPassword(String userId, String userPassword) {
        // todo#11 -PreparedStatement- 아이디, 비밀번호가 일치하는 회원조회
        String sql = "SELECT * FROM users WHERE user_id = ? AND user_password = ?";

        try (Connection conn = DbUtils.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, userId);
            pstmt.setString(2, userPassword);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new User(
                            rs.getString("user_id"),
                            rs.getString("user_name"),
                            rs.getString("user_password")
                    ));
                }
            }
        } catch (SQLException e) {
            log.error("findByUserIdAndUserPassword 에러", e);
        }

        return Optional.empty();
    }

    @Override
    public Optional<User> findById(String userId) {
        // todo#12-PreparedStatement-회원조회
        String sql = "SELECT * FROM users WHERE user_id = ?";

        try (Connection conn = DbUtils.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, userId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new User(
                            rs.getString("user_id"),
                            rs.getString("user_name"),
                            rs.getString("user_password")
                    ));
                }
            }
        } catch (SQLException e) {
            log.error("findById 에러", e);
        }

        return Optional.empty();
    }

    @Override
    public int save(User user) {
        // todo#13-PreparedStatement-회원저장
        String sql = "INSERT INTO users (user_id, user_name, user_password) VALUES (?, ?, ?)";

        try (Connection conn = DbUtils.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, user.getUserId());
            pstmt.setString(2, user.getUserName());
            pstmt.setString(3, user.getUserPassword());

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            log.error("save 에러", e);
        }
        return 0;
    }

    @Override
    public int updateUserPasswordByUserId(String userId, String userPassword) {
        // todo#14-PreparedStatement-회원정보 수정
        String sql = "UPDATE users SET user_password = ? WHERE user_id = ?";

        try (Connection conn = DbUtils.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, userPassword);
            pstmt.setString(2, userId);

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            log.error("updateUserPasswordByUserId 에러", e);
        }
        return 0;
    }

    @Override
    public int deleteByUserId(String userId) {
        // todo#15-PreparedStatement-회원삭제
        String sql = "DELETE FROM users WHERE user_id = ?";

        try (Connection conn = DbUtils.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, userId);

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            log.error("deleteByUserId 에러", e);
        }
        return 0;
    }
}