package com.code.kata.service;


import com.code.kata.model.Account;
import com.code.kata.model.Money;

/**
 * TransferService
 *
 * @author papan.yongmalwong
 * @version TransferService.java v1.0 2026-04-02
 */
public interface TransferService {

    void transfer(Account from, Account to, Money transferAmount);
}
