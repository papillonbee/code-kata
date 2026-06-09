package com.code.kata.repository;


import com.code.kata.model.Account;
import com.code.kata.model.Money;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * AccountRepositoryImpl
 *
 * @author papan.yongmalwong
 * @version AccountRepositoryImpl.java v1.0 2026-04-02
 */
public class AccountRepositoryImpl implements AccountRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(AccountRepositoryImpl.class);

    private final ConcurrentMap<Integer, Account> accounts = new ConcurrentHashMap<>();

    private static final Currency DEFAULT_CCY = Currency.getInstance("SGD");

    @Override
    public void createAccount(int id) {

        // optimistic lock, idempotent by id

        /**
         * db equivalent: insert ignore into account_tab (id, balance, ccy) values('1', '0.00', 'SGD');
         *
         * account_tab
         * PK: id
         */

        accounts.computeIfAbsent(id, accountId -> {
            Money initialBalance = new Money(BigDecimal.ZERO, DEFAULT_CCY);
            return new Account(accountId, initialBalance);
        });
    }

    @Override
    public Account queryAccountById(int id) {
        return accounts.get(id);
    }

    @Override
    public void saveAccountBalance(Account account) {
        if (account == null) throw new IllegalArgumentException("account cannot be null");

        // optimistic lock

        /**
         * db equivalent, update account_tab set balance=${balance} where id=${id};
         *
         * with currency mismatch check prior to the update
         */

        int id = account.getId();

        Account prev = accounts.get(id);
        if (prev == null) {
            LOGGER.warn("account[id={}] not created before", id);
            return;
        }

        Money prevBalance = prev.getBalance();
        Money balance = account.getBalance();

        Currency prevCcy = prevBalance.getCurrency();
        Currency ccy = balance.getCurrency();
        if (!Objects.equals(prevCcy, ccy)) {
            LOGGER.error("account[id={}] currency mismatch, previous: {}, new: {}", id, prevCcy, ccy);
            return;
        }

        LOGGER.info("saving account[id={}] balance, previous: {}, new: {}", id, prevBalance.getAmount(),
                balance.getAmount());
        accounts.put(id, account);
    }
}
