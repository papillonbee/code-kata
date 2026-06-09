package com.code.kata.service;


import com.code.kata.model.Account;
import com.code.kata.model.Money;
import com.code.kata.repository.AccountRepository;

/**
 * TransferServiceImpl
 *
 * @author papan.yongmalwong
 * @version TransferServiceImpl.java v1.0 2026-04-02
 */
public class TransferServiceImpl implements TransferService {

    private AccountRepository accountRepository;

    public TransferServiceImpl(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public void transfer(Account from, Account to, Money transferAmount) {
        if (from == null || to == null) throw new IllegalArgumentException("account(s) cannot be null");
        if (transferAmount == null) throw new IllegalArgumentException("transfer amount cannot be null");

        // always assign smaller id as first lock
        Account firstAccount = from.getId() < to.getId() ? from : to;
        Account secondAccount = from.getId() < to.getId() ? to : from;

        /**
         * prevent deadlock
         *
         * e.g. use from (account) as first lock, to (account) as second lock
         *
         * invoke transfer A->B (thread 1)
         * invoke transfer B->A (thread 2)
         *
         * thread 1
         * - acquire lock A
         * - wait thread 2 to release lock B
         *
         * thread 2
         * - acquire lock B
         * - wait thread 1 to release for lock A
         */

        /**
         * db equivalent:
         *
         * begin;
         *
         * select * from account_tab where id=${fromId} for update;
         * select * from account_tab where id=${toId} for update;
         *
         * update account_tab set balance=${fromNewBalance} where id=${fromId};
         * update account_tab set balance=${toNewBalance} where id=${toId};
         *
         * commit;
         */

        synchronized (firstAccount.getLock()) {
            synchronized (secondAccount.getLock()) {
//         synchronized (from.getLock()) {
//             synchronized (to.getLock()) {
                Money fromBalance = from.getBalance();
                Money toBalance = to.getBalance();

                Money fromNewBalance = fromBalance.deduct(transferAmount);
                Money toNewBalance = toBalance.add(transferAmount);

                from.setBalance(fromNewBalance);
                to.setBalance(toNewBalance);

                accountRepository.saveAccountBalance(from);
                accountRepository.saveAccountBalance(to);
            }
        }
    }
}
