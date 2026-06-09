package com.code.kata.model;


/**
 * Account
 *
 * @author papan.yongmalwong
 * @version Account.java v1.0 2026-04-02
 */
public class Account {

    private final int id;

    private Money balance;

    private final Object lock = new Object();

    public Account(int id, Money balance) {
        this.id = id;
        this.balance = balance;
    }

    public int getId() {
        return id;
    }

    public Money getBalance() {
        return balance;
    }

    public void setBalance(Money balance) {
        this.balance = balance;
    }

    public Object getLock() {
        return lock;
    }
}
