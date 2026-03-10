package com.nhnacademy.jdbc.club.repository.impl;

import com.nhnacademy.jdbc.club.domain.ClubStudent;
import com.nhnacademy.jdbc.club.repository.ClubRegistrationRepository;
import lombok.extern.slf4j.Slf4j;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

@Slf4j
public class ClubRegistrationRepositoryImpl implements ClubRegistrationRepository {

    // 주의: 매핑 테이블 이름이 club_registration 이라고 가정했습니다.
    // 실제 테이블 스키마와 ClubStudent 생성자 파라미터 구조에 맞게 컬럼명 등을 살짝 다듬어 주세요.

    @Override
    public int save(Connection connection, String studentId, String clubId) {
        //todo#11 - 학생 -> 클럽 등록, executeUpdate() 결과를 반환
        String sql = "INSERT INTO club_registration (student_id, club_id) VALUES (?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, studentId);
            pstmt.setString(2, clubId);
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("클럽 등록 중 오류 발생", e);
        }
    }

    @Override
    public int deleteByStudentIdAndClubId(Connection connection, String studentId, String clubId) {
        //todo#12 - 학생 -> 클럽 탈퇴, executeUpdate() 결과를 반환
        String sql = "DELETE FROM club_registration WHERE student_id = ? AND club_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, studentId);
            pstmt.setString(2, clubId);
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("클럽 탈퇴 중 오류 발생", e);
        }
    }

    @Override
    public List<ClubStudent> findClubStudentsByStudentId(Connection connection, String studentId) {
        //todo#13 - 학생 -> 클럽 조회 (주석 오타 수정: executeUpdate 아님)
        String sql = "SELECT s.id, s.name, c.club_id, c.club_name " +
                "FROM jdbc_students s " +
                "JOIN club_registration cr ON s.id = cr.student_id " +
                "JOIN club c ON cr.club_id = c.club_id " +
                "WHERE s.id = ?";

        List<ClubStudent> result = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, studentId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    result.add(new ClubStudent(
                            rs.getString("id"),
                            rs.getString("name"),
                            rs.getString("club_id"),
                            rs.getString("club_name")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("특정 학생의 클럽 조회 중 오류 발생", e);
        }
        return result;
    }

    @Override
    public List<ClubStudent> findClubStudents(Connection connection) {
        //todo#21 - join (INNER JOIN)
        String sql = "SELECT s.id, s.name, c.club_id, c.club_name " +
                "FROM jdbc_students s " +
                "JOIN club_registration cr ON s.id = cr.student_id " +
                "JOIN club c ON cr.club_id = c.club_id";
        return executeQueryToList(connection, sql);
    }

    @Override
    public List<ClubStudent> findClubStudents_left_join(Connection connection) {
        //todo#22 - left join
        String sql = "SELECT s.id, s.name, c.club_id, c.club_name " +
                "FROM jdbc_students s " +
                "LEFT JOIN club_registration cr ON s.id = cr.student_id " +
                "LEFT JOIN club c ON cr.club_id = c.club_id";
        return executeQueryToList(connection, sql);
    }

    @Override
    public List<ClubStudent> findClubStudents_right_join(Connection connection) {
        //todo#23 - right join
        String sql = "SELECT s.id, s.name, c.club_id, c.club_name " +
                "FROM jdbc_students s " +
                "RIGHT JOIN club_registration cr ON s.id = cr.student_id " +
                "RIGHT JOIN club c ON cr.club_id = c.club_id";
        return executeQueryToList(connection, sql);
    }

    @Override
    public List<ClubStudent> findClubStudents_full_join(Connection connection) {
        //todo#24 - full join = left join union right join
        String sql = "SELECT s.id, s.name, c.club_id, c.club_name " +
                "FROM jdbc_students s LEFT JOIN club_registration cr ON s.id = cr.student_id LEFT JOIN club c ON cr.club_id = c.club_id " +
                "UNION " +
                "SELECT s.id, s.name, c.club_id, c.club_name " +
                "FROM jdbc_students s RIGHT JOIN club_registration cr ON s.id = cr.student_id RIGHT JOIN club c ON cr.club_id = c.club_id";
        return executeQueryToList(connection, sql);
    }

    @Override
    public List<ClubStudent> findClubStudents_left_excluding_join(Connection connection) {
        //todo#25 - left excluding join (학생 중 동아리가 없는 학생)
        String sql = "SELECT s.id, s.name, c.club_id, c.club_name " +
                "FROM jdbc_students s " +
                "LEFT JOIN club_registration cr ON s.id = cr.student_id " +
                "LEFT JOIN club c ON cr.club_id = c.club_id " +
                "WHERE c.club_id IS NULL";
        return executeQueryToList(connection, sql);
    }

    @Override
    public List<ClubStudent> findClubStudents_right_excluding_join(Connection connection) {
        //todo#26 - right excluding join (동아리 중 소속 학생이 없는 동아리)
        String sql = "SELECT s.id, s.name, c.club_id, c.club_name " +
                "FROM jdbc_students s " +
                "RIGHT JOIN club_registration cr ON s.id = cr.student_id " +
                "RIGHT JOIN club c ON cr.club_id = c.club_id " +
                "WHERE s.id IS NULL";
        return executeQueryToList(connection, sql);
    }

    @Override
    public List<ClubStudent> findClubStudents_outher_excluding_join(Connection connection) {
        //todo#27 - outer_excluding_join = left excluding join union right excluding join
        String sql = "SELECT s.id, s.name, c.club_id, c.club_name " +
                "FROM jdbc_students s LEFT JOIN club_registration cr ON s.id = cr.student_id LEFT JOIN club c ON cr.club_id = c.club_id WHERE c.club_id IS NULL " +
                "UNION " +
                "SELECT s.id, s.name, c.club_id, c.club_name " +
                "FROM jdbc_students s RIGHT JOIN club_registration cr ON s.id = cr.student_id RIGHT JOIN club c ON cr.club_id = c.club_id WHERE s.id IS NULL";
        return executeQueryToList(connection, sql);
    }

    // 반복되는 ResultSet 추출 로직을 처리하기 위한 내부 헬퍼 메서드
    private List<ClubStudent> executeQueryToList(Connection connection, String sql) {
        List<ClubStudent> result = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                result.add(new ClubStudent(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("club_id"),
                        rs.getString("club_name")
                ));
            }
        } catch (SQLException e) {
            log.error("JOIN 조회 중 오류 발생", e);
            throw new RuntimeException("조회 실패", e);
        }
        return result;
    }
}