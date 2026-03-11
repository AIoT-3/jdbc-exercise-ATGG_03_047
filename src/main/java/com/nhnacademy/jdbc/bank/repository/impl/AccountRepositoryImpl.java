package com.nhnacademy.jdbc.bank.repository.impl;

import com.nhnacademy.jdbc.bank.domain.Account;
import com.nhnacademy.jdbc.bank.repository.AccountRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class AccountRepositoryImpl implements AccountRepository {

    // 테이블명(account)과 컬럼명(account_number, name, balance)은
    // 실제 데이터베이스 스키마에 맞게 조정이 필요할 수 있습니다.

    @Override
    public Optional<Account> findByAccountNumber(Connection connection, long accountNumber){
        //todo#1 계좌-조회
        String sql = "SELECT account_number, name, balance FROM account WHERE account_number = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setLong(1, accountNumber);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Account account = new Account(
                            rs.getLong("account_number"),
                            rs.getString("name"),
                            rs.getLong("balance")
                    );
                    return Optional.of(account);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("계좌 조회 중 오류 발생", e);
        }
        return Optional.empty();
    }

    @Override
    public int save(Connection connection, Account account) {
        //todo#2 계좌-등록, executeUpdate() 결과를 반환 합니다.
        String sql = "INSERT INTO account (account_number, name, balance) VALUES (?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setLong(1, account.getAccountNumber());
            pstmt.setString(2, account.getName());
            pstmt.setLong(3, account.getBalance());

            return pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("계좌 등록 중 오류 발생", e);
        }
    }

    @Override
    public int countByAccountNumber(Connection connection, long accountNumber){
        //todo#3 select count(*)를 이용해서 계좌의 개수를 count해서 반환
        String sql = "SELECT COUNT(*) FROM account WHERE account_number = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setLong(1, accountNumber);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1); // 첫 번째 컬럼인 COUNT(*)의 결과를 가져옵니다.
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("계좌 개수 조회 중 오류 발생", e);
        }
        return 0;
    }

    @Override
    public int deposit(Connection connection, long accountNumber, long amount){
        //todo#4 입금, executeUpdate() 결과를 반환 합니다.
        String sql = "UPDATE account SET balance = balance + ? WHERE account_number = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setLong(1, amount);
            pstmt.setLong(2, accountNumber);

            return pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("입금 처리 중 오류 발생", e);
        }
    }

    @Override
    public int withdraw(Connection connection, long accountNumber, long amount){
        //todo#5 출금, executeUpdate() 결과를 반환 합니다.
        // 기존 balance에서 amount만큼 빼줍니다.
        String sql = "UPDATE account SET balance = balance - ? WHERE account_number = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setLong(1, amount);
            pstmt.setLong(2, accountNumber);

            return pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("출금 처리 중 오류 발생", e);
        }
    }

    @Override
    public int deleteByAccountNumber(Connection connection, long accountNumber) {
        //todo#6 계좌 삭제, executeUpdate() 결과를 반환 합니다.
        String sql = "DELETE FROM account WHERE account_number = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setLong(1, accountNumber);

            return pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("계좌 삭제 중 오류 발생", e);
        }
    }
}