package com.nhnacademy.jdbc.club.repository.impl;

import com.nhnacademy.jdbc.club.domain.Club;
import com.nhnacademy.jdbc.club.repository.ClubRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class ClubRepositoryImpl implements ClubRepository {

    @Override
    public Optional<Club> findByClubId(Connection connection, String clubId) {
        //todo#3 club 조회
        String sql = "SELECT club_id, club_name, club_created_at FROM club WHERE club_id = ?";

        // 주의: 파라미터로 받은 connection은 여기서 닫지 않으므로 try-with-resources에 넣지 않습니다.
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, clubId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Club club = new Club(
                            rs.getString("club_id"),
                            rs.getString("club_name"),
                            rs.getTimestamp("club_created_at").toLocalDateTime()
                    );
                    return Optional.of(club);
                }
            }
        } catch (SQLException e) {
            // 예외 발생 시 RuntimeException으로 감싸서 던져줍니다.
            throw new RuntimeException("findByClubId 조회 중 오류 발생", e);
        }

        return Optional.empty();
    }

    @Override
    public int save(Connection connection, Club club) {
        //todo#4 club 생성, executeUpdate() 결과를 반환
        String sql = "INSERT INTO club (club_id, club_name, club_created_at) VALUES (?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, club.getClubId());
            pstmt.setString(2, club.getClubName());
            // LocalDateTime을 데이터베이스의 Timestamp 타입으로 변환하여 저장
            pstmt.setTimestamp(3, java.sql.Timestamp.valueOf(club.getClubCreatedAt()));

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("save 중 오류 발생", e);
        }
    }

    @Override
    public int update(Connection connection, Club club) {
        //todo#5 club 수정, clubName을 수정합니다. executeUpdate()결과를 반환
        String sql = "UPDATE club SET club_name = ? WHERE club_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, club.getClubName());
            pstmt.setString(2, club.getClubId());

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("update 중 오류 발생", e);
        }
    }

    @Override
    public int deleteByClubId(Connection connection, String clubId) {
        //todo#6 club 삭제, executeUpdate()결과 반환
        String sql = "DELETE FROM club WHERE club_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, clubId);

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("deleteByClubId 중 오류 발생", e);
        }
    }

    @Override
    public int countByClubId(Connection connection, String clubId) {
        //todo#7 clubId에 해당하는 club의 count를 반환
        String sql = "SELECT count(*) FROM club WHERE club_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, clubId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1); // 첫 번째 컬럼(count 결과)의 값을 가져옵니다.
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("countByClubId 조회 중 오류 발생", e);
        }

        return 0;
    }
}