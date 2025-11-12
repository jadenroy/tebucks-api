package com.techelevator.tebucks.service;

import com.techelevator.tebucks.dao.AccountDao;
import com.techelevator.tebucks.model.Account;
import com.techelevator.tebucks.exception.DaoException;
import org.springframework.stereotype.Service;

@Service
public class AccountService {

    private final AccountDao accountDao;

    public AccountService(AccountDao accountDao) {
        this.accountDao = accountDao;
    }

    /**
     * Get the account for a given username.
     */
    public Account getAccount(String username) {
        Account account = accountDao.getAccountByUsername(username);
        if (account == null) {
            throw new DaoException("Account not found for user: " + username);
        }
        return account;
    }

    /**
     * Check if the user has sufficient balance for a transfer.
     */
    public void validateSufficientBalance(Account account, java.math.BigDecimal amount) {
        if (account.getBalance().compareTo(amount) < 0) {
            throw new DaoException("Insufficient balance.");
        }
    }

    /**
     * Update balance for a user.
     */
    public void updateBalance(int userId, java.math.BigDecimal newBalance) {
        accountDao.updateBalance(userId, newBalance);
    }
}
