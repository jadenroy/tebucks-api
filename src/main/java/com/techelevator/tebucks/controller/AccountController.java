package com.techelevator.tebucks.controller;

import com.techelevator.tebucks.dao.AccountDao;
import com.techelevator.tebucks.dao.TransferDao;
import com.techelevator.tebucks.model.Account;
import com.techelevator.tebucks.model.Transfer;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@PreAuthorize("isAuthenticated()")
@RequestMapping("/api/account")
public class AccountController {

    private final AccountDao accountDao;
    private final TransferDao transferDao;

    public AccountController(AccountDao accountDao, TransferDao transferDao) {
        this.accountDao = accountDao;
        this.transferDao = transferDao;
    }



    @GetMapping("/balance")
    public Account getBalance(Principal principal) {
        // will implement getAccountByUsername() in AccountDao
        return accountDao.getAccountByUsername(principal.getName());
    }

    @GetMapping("/transfers")
    public List<Transfer> getTransfers(Principal principal) {
        // will implement getTransfersByUsername() in TransferDao
        return transferDao.getTransfersByUsername(principal.getName());
    }
}
