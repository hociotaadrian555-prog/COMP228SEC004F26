
package com.ah.week12.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.ah.week12.dao.AccountDAO;
import com.ah.week12.dao.TransactionDAO;
import com.ah.week12.model.AccountClass;
import com.ah.week12.model.BankTransaction;

public class ATMService {

    private AccountDAO accountDAO = new AccountDAO();
    private TransactionDAO transactionDAO = new TransactionDAO();

    public AccountClass login(String accountNumber) {

        return accountDAO.getAccount(accountNumber);
    }

    public boolean deposit(int accountId, BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        AccountClass account = accountDAO.getAccountById(accountId);

        if (account == null) {
            return false;
        }

        BigDecimal newBalance = account.getBalance().add(amount);

        boolean updated = accountDAO.updateBalance(accountId, newBalance);

        if (updated) {
            BankTransaction transaction = new BankTransaction(
                    0,
                    accountId,
                    "DEPOSIT",
                    amount,
                    LocalDateTime.now()
            );

            return transactionDAO.saveTransaction(transaction);
        }

        return false;
    }

    public boolean withdraw(int accountId, BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        AccountClass account = accountDAO.getAccountById(accountId);

        if (account == null || account.getBalance().compareTo(amount) < 0) {
            return false;
        }

        BigDecimal newBalance = account.getBalance().subtract(amount);

        boolean updated = accountDAO.updateBalance(accountId, newBalance);

        if (updated) {
            BankTransaction transaction = new BankTransaction(
                    0,
                    accountId,
                    "WITHDRAWAL",
                    amount,
                    LocalDateTime.now()
            );

            return transactionDAO.saveTransaction(transaction);
        }

        return false;
    }
}
