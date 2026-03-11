package com.nhnacademy.jdbc.bank.service.impl;

import com.nhnacademy.jdbc.bank.domain.Account;
import com.nhnacademy.jdbc.bank.exception.AccountAreadyExistException;
import com.nhnacademy.jdbc.bank.exception.AccountNotFoundException;
import com.nhnacademy.jdbc.bank.exception.BalanceNotEnoughException;
import com.nhnacademy.jdbc.bank.repository.AccountRepository;
import com.nhnacademy.jdbc.bank.repository.impl.AccountRepositoryImpl;
import com.nhnacademy.jdbc.bank.service.BankService;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class BankServiceImpl implements BankService {

    private final AccountRepository accountRepository;

    public BankServiceImpl(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public Account getAccount(Connection connection, long accountNumber){
        //todo#11 계좌-조회

        return accountRepository.findByAccountNumber(connection, accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
    }

    @Override
    public void createAccount(Connection connection, Account account){
        //todo#12 계좌-등록
        long accountNumber = account.getAccountNumber();
        if(isExistAccount(connection, accountNumber)) {
            throw new AccountAreadyExistException(accountNumber);
        }
        accountRepository.save(connection, account);

    }

    @Override
    public boolean depositAccount(Connection connection, long accountNumber, long amount){
        //todo#13 예금, 계좌가 존재하는지 체크 -> 예금실행 -> 성공 true, 실패 false;
        if(!isExistAccount(connection, accountNumber)) {
            throw new AccountNotFoundException(accountNumber);
        }
        return accountRepository.deposit(connection, accountNumber, amount) >0;
    }

    @Override
    public boolean withdrawAccount(Connection connection, long accountNumber, long amount){
        //todo#14 출금, 계좌가 존재하는지 체크 ->  출금가능여부 체크 -> 출금실행, 성공 true, 실폐 false 반환

        Account account = getAccount(connection, accountNumber);
        if (!account.isWithdraw(amount)){
            throw new BalanceNotEnoughException(accountNumber);
        }

        return accountRepository.deposit(connection, accountNumber, amount) >0;
    }

    @Override
    public void transferAmount(Connection connection, long accountNumberFrom, long accountNumberTo, long amount){
        //todo#15 계좌 이체 accountNumberFrom -> accountNumberTo 으로 amount만큼 이체
        Account fromAccount = getAccount(connection,accountNumberFrom);
        if(!isExistAccount(connection, accountNumberTo)) {
            throw new AccountNotFoundException(accountNumberTo);
        }
        if(!fromAccount.isWithdraw(amount)){
            throw new BalanceNotEnoughException(amount);
        }

        accountRepository.withdraw(connection,accountNumberFrom,amount);
        accountRepository.deposit(connection,accountNumberTo,amount);
    }

    @Override
    public boolean isExistAccount(Connection connection, long accountNumber){
        //todo#16 Account가 존재하면 true , 존재하지 않다면 false

        return accountRepository.countByAccountNumber(connection,accountNumber)>0;
    }

    @Override
    public void dropAccount(Connection connection, long accountNumber) {
        //todo#17 account 삭제
        if(!isExistAccount(connection, accountNumber)){
            throw new AccountNotFoundException(accountNumber);
        }
        accountRepository.deleteByAccountNumber(connection,accountNumber);
    }

}