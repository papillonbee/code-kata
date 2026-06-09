package com.code.kata.service;


import com.code.kata.model.Account;
import com.code.kata.model.Money;
import com.code.kata.repository.AccountRepository;
import com.code.kata.repository.AccountRepositoryImpl;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Currency;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * TransferServiceImplTest
 *
 * @author papan.yongmalwong
 * @version TransferServiceImplTest.java v1.0 2026-04-02
 */
public class TransferServiceImplTest {

    TransferService transferService;

    AccountRepository accountRepository;

    @Before
    public void beforeEach() {
        accountRepository = new AccountRepositoryImpl();
        transferService = new TransferServiceImpl(accountRepository);
    }

    @Test
    public void transferFromAToBSuccessfully() {
        accountRepository.createAccount(1);
        accountRepository.createAccount(2);

        Account accountA = accountRepository.queryAccountById(1);
        Account accountB = accountRepository.queryAccountById(2);

        Money transferAmount = new Money(new BigDecimal("1.23"), Currency.getInstance("SGD"));

        transferService.transfer(accountA, accountB, transferAmount);

        Assert.assertEquals(new BigDecimal("-1.23"), accountA.getBalance().getAmount());
        Assert.assertEquals(new BigDecimal("1.23"), accountB.getBalance().getAmount());
    }

    @Test
    public void transferFromAToBAndBToAConcurrentlyNoDeadlock() throws InterruptedException, ExecutionException, TimeoutException {
        accountRepository.createAccount(1);
        accountRepository.createAccount(2);

        Account accountA = accountRepository.queryAccountById(1);
        Account accountB = accountRepository.queryAccountById(2);

        Currency ccy = Currency.getInstance("SGD");

        accountA.setBalance(accountA.getBalance().add(new Money(new BigDecimal("100.00"), ccy)));
        accountRepository.saveAccountBalance(accountA);

        accountB.setBalance(accountB.getBalance().add(new Money(new BigDecimal("20.00"), ccy)));
        accountRepository.saveAccountBalance(accountB);

        Money transferAmount = new Money(new BigDecimal("1.23"), Currency.getInstance("SGD"));

        ExecutorService executorService = Executors.newFixedThreadPool(2);


        Callable<Void> task1 = () -> {
            transferService.transfer(accountA, accountB, transferAmount);
            return null;
        };
        Callable<Void> task2 = () -> {
            transferService.transfer(accountB, accountA, transferAmount);
            return null;
        };
        List<Callable<Void>> tasks = Arrays.asList(task1, task2);

        List<Future<Void>> futures = executorService.invokeAll(tasks, 2, TimeUnit.SECONDS);
        for (Future<Void> future : futures) {
            Assert.assertFalse(future.isCancelled());
        }

        Assert.assertEquals(new BigDecimal("100.00"), accountA.getBalance().getAmount());
        Assert.assertEquals(new BigDecimal("20.00"), accountB.getBalance().getAmount());

        executorService.shutdown();
        executorService.awaitTermination(5, TimeUnit.SECONDS);
    }
}
