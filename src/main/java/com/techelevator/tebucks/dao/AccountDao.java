package com.techelevator.tebucks.dao;

import com.techelevator.tebucks.model.Account;

import java.math.BigDecimal;

public interface AccountDao {

    Account getAccountByUsername(String username);
    Account getAccountById(int id);

    void updateBalance(int userId, BigDecimal subtract);
}
