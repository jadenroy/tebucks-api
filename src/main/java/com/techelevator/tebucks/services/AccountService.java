package com.techelevator.tebucks.services;

import com.techelevator.tebucks.dao.AccountDao;
import com.techelevator.tebucks.dao.TransferDao;
import com.techelevator.tebucks.exception.DaoException;
import com.techelevator.tebucks.model.Account;
import com.techelevator.tebucks.model.Transfer;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccountService {

    private final AccountDao accountDao;
    private final TransferDao transferDao;

    public AccountService(AccountDao accountDao, TransferDao transferDao) {
        this.accountDao = accountDao;
        this.transferDao = transferDao;
    }

    // Get account by username (for /balance)
    public Account getAccountByUsername(String username) {
        return accountDao.getAccountByUsername(username);
    }

    public List<Transfer> getTransfersByUsername(String username) {
        try {
            return transferDao.getTransfersByUsername(username);
        } catch (Exception e) {
            throw new DaoException("Failed to fetch transfers for user: " + username, e);
        }
    }
}
