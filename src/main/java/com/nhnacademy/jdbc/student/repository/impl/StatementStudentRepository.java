package com.nhnacademy.jdbc.student.repository.impl;

import com.nhnacademy.jdbc.student.domain.Student;
import com.nhnacademy.jdbc.student.repository.StudentRepository;
import com.nhnacademy.jdbc.util.DbUtils;
import lombok.extern.slf4j.Slf4j;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@Slf4j
public class StatementStudentRepository implements StudentRepository {

    @Override
    public int save(Student student) {
        // #1 insert student
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        String sql = String.format("INSERT INTO jdbc_students(id, name, gender, age, created_at) VALUES ('%s', '%s', '%s', %d, '%s')",
                student.getId(),
                student.getName(),
                student.getGender(),
                student.getAge(),
                student.getCreatedAt().format(formatter)
        );

        try (Connection conn = DbUtils.getConnection();
             Statement stmt = conn.createStatement()) {

            return stmt.executeUpdate(sql);
        } catch (SQLException e) {
            throw new RuntimeException("학생 정보 저장 중 DB 오류 발생 (ID: " + student.getId() + ")", e);
        }
    }

    @Override
    public Optional<Student> findById(String id) {
        // #2 student 조회
        String sql = String.format("SELECT id, name, gender, age, created_at FROM jdbc_students WHERE id = '%s'", id);

        // Connection과 Statement를 try-with-resources로 안전하게 관리
        try (Connection conn = DbUtils.getConnection();
             Statement stmt = conn.createStatement()) {

            // ResultSet도 try-with-resources로 관리
            try (ResultSet rs = stmt.executeQuery(sql)) {
                if (rs.next()) {
                    Student student = new Student(
                            rs.getString("id"),
                            rs.getString("name"),
                            Student.GENDER.valueOf(rs.getString("gender").toUpperCase()),
                            rs.getInt("age"),
                            rs.getObject("created_at", LocalDateTime.class)
                    );
                    return Optional.of(student);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("학생 정보 조회 중 DB 오류 발생 (ID: " + id + ")", e);
        }
        return Optional.empty();
    }

    @Override
    public int update(Student student){
        // #3 student 수정, name <- 수정합니다.
        String sql = String.format("UPDATE jdbc_students SET name = '%s', gender = '%s', age = %d WHERE id = '%s'",
                student.getName(),
                student.getGender().name(),
                student.getAge(),
                student.getId()
        );
        try (Connection conn = DbUtils.getConnection();
             Statement stmt = conn.createStatement()) {

            return stmt.executeUpdate(sql);
        } catch (SQLException e) {
            throw new RuntimeException("학생 정보 수정 중 DB 오류 발생 (ID: " + student.getId() + ")", e);
        }
    }

    @Override
    public int deleteById(String id){
        // #4 student 삭제
        String sql = String.format("DELETE FROM jdbc_students WHERE id = '%s'", id);
        try (Connection conn = DbUtils.getConnection();
             Statement stmt = conn.createStatement()) {

            return stmt.executeUpdate(sql);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}