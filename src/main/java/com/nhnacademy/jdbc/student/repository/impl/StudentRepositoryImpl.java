package com.nhnacademy.jdbc.student.repository.impl;

import com.nhnacademy.jdbc.student.domain.Student;
import com.nhnacademy.jdbc.student.repository.StudentRepository;
import lombok.extern.slf4j.Slf4j;

import java.sql.*;
import java.util.Optional;

@Slf4j
public class StudentRepositoryImpl implements StudentRepository {

    @Override
    public int save(Connection connection, Student student){
        //todo#2 학생등록
        String sql = "INSERT INTO jdbc_students (id, name, gender, age) VALUES (?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, student.getId());
            pstmt.setString(2, student.getName());

            pstmt.setString(3, student.getGender().name());

            pstmt.setInt(4, student.getAge());

            return pstmt.executeUpdate();
        } catch (SQLException e) {
            log.error("학생 등록 중 오류 발생", e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Student> findById(Connection connection, String id){
        //todo#3 학생조회
        String sql = "SELECT id, name, gender, age, created_at FROM jdbc_students WHERE id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Student student = new Student(
                            rs.getString("id"),
                            rs.getString("name"),
                            Student.GENDER.valueOf(rs.getString("gender")),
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
    public int update(Connection connection, Student student){
        //todo#4 학생수정
        String sql = "UPDATE jdbc_students SET name = ?, gender = ?, age = ? WHERE id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, student.getName());

            // 해결: 여기도 마찬가지로 String으로 변환해서 넣어줍니다.
            pstmt.setString(2, student.getGender().name());

            pstmt.setInt(3, student.getAge());
            pstmt.setString(4, student.getId());

            return pstmt.executeUpdate();
        } catch (SQLException e) {
            log.error("학생 수정 중 오류 발생", e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public int deleteById(Connection connection, String id){
        //todo#5 학생삭제
        String sql = "DELETE FROM jdbc_students WHERE id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, id);

            return pstmt.executeUpdate();
        } catch (SQLException e) {
            log.error("학생 삭제 중 오류 발생", e);
            throw new RuntimeException(e);
        }
    }
}