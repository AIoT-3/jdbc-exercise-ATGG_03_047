package com.nhnacademy.jdbc.student.repository.impl;

import com.nhnacademy.jdbc.student.domain.Student; // (주의) Enum 패키지에 맞게 import 확인 필요
import com.nhnacademy.jdbc.student.domain.Student;
import com.nhnacademy.jdbc.student.repository.StudentRepository;
import com.nhnacademy.jdbc.util.DbUtils;
import lombok.extern.slf4j.Slf4j;

import java.sql.*;
import java.util.Optional;

@Slf4j
public class PreparedStatementStudentRepository implements StudentRepository {

    @Override
    public int save(Student student){
        //todo#1 학생 등록
        String sql = "INSERT INTO jdbc_students (id, name, gender, age) VALUES (?, ?, ?, ?)";

        // DbUtils를 통해 Connection을 직접 획득하고 try-with-resources로 자동 반납
        try (Connection connection = DbUtils.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {

            pstmt.setString(1, student.getId());
            pstmt.setString(2, student.getName());
            pstmt.setString(3, student.getGender().name()); // 직접 찾아내신 .name() 적용
            pstmt.setInt(4, student.getAge());

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            log.error("학생 등록 중 오류 발생", e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Student> findById(String id){
        //todo#2 학생 조회
        String sql = "SELECT id, name, gender, age, created_at FROM jdbc_students WHERE id = ?";

        try (Connection connection = DbUtils.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {

            pstmt.setString(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Student student = new Student(
                            rs.getString("id"),
                            rs.getString("name"),
                            Student.GENDER.valueOf(rs.getString("gender")), // DB 문자열을 다시 Enum으로 변환
                            rs.getInt("age"),
                            rs.getTimestamp("created_at").toLocalDateTime()
                    );
                    return Optional.of(student);
                }
            }

        } catch (SQLException e) {
            log.error("학생 조회 중 오류 발생", e);
            throw new RuntimeException(e);
        }
        return Optional.empty();
    }

    @Override
    public int update(Student student){
        //todo#3 학생 수정 , name 수정
        // 요구사항에 맞춰 name 컬럼만 업데이트하도록 SQL 구성
        String sql = "UPDATE jdbc_students SET name = ? WHERE id = ?";

        try (Connection connection = DbUtils.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {

            pstmt.setString(1, student.getName());
            pstmt.setString(2, student.getId());

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            log.error("학생 수정 중 오류 발생", e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public int deleteById(String id){
        //todo#4 학생 삭제
        String sql = "DELETE FROM jdbc_students WHERE id = ?";

        try (Connection connection = DbUtils.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {

            pstmt.setString(1, id);

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            log.error("학생 삭제 중 오류 발생", e);
            throw new RuntimeException(e);
        }
    }
}