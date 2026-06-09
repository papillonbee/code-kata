package com.code.kata.repository;


import com.code.kata.model.Account;

/**
 * AccountRepository
 *
 * @author papan.yongmalwong
 * @version AccountRepository.java v1.0 2026-04-02
 */
public interface AccountRepository {

    void createAccount(int id);

    Account queryAccountById(int id);

    void saveAccountBalance(Account account);
}
