package com.techelevator.tebucks.services;

import com.techelevator.tebucks.dao.AccountDao;
import com.techelevator.tebucks.dao.TransferDao;
import com.techelevator.tebucks.dao.UserDao;
import com.techelevator.tebucks.model.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class TransferService {

    private final TransferDao transferDao;
    private final UserDao userDao;
    private final AccountDao accountDao;

    public TransferService(TransferDao transferDao, UserDao userDao, AccountDao accountDao) {
        this.transferDao = transferDao;
        this.userDao = userDao;
        this.accountDao = accountDao;
    }

    // Get all transfers for a user
    public List<Transfer> getTransfersByUsername(String username) {
        return transferDao.getTransfersByUsername(username);
    }

    // Get a specific transfer by ID
    public Transfer getTransferById(int transferId) {
        return transferDao.findById(transferId);
    }

    // Create a new transfer
    public Transfer createTransfer(NewTransferDto dto, String username) {
        User sender = userDao.getUserById(dto.getUserFrom());
        User receiver = userDao.getUserById(dto.getUserTo());

        Account senderAccount = accountDao.getAccountByUsername(sender.getUsername());
        Account receiverAccount = accountDao.getAccountByUsername(receiver.getUsername());

        if (dto.getAmount().compareTo(BigDecimal.ZERO)  <= 0) {
            // Must be positive
        }

        if (dto.getUserFrom() == dto.getUserTo()) {
            // Cannot transfer to self
        }

        String type = dto.getTransferType();
        String status = type.equalsIgnoreCase("Send") ? "Approved" : "Pending";

        if (type.equalsIgnoreCase("Send") && senderAccount.getBalance().compareTo(dto.getAmount()) < 0) {
            // Insufficient funds
        }

        Transfer returnedTransfer = transferDao.createTransfer(dto, username);

        if (status.equals("Approved")) {
            senderAccount.setBalance(senderAccount.getBalance().subtract(dto.getAmount()));
            receiverAccount.setBalance(receiverAccount.getBalance().add(dto.getAmount()));
        }

        if (dto.getAmount().compareTo(new BigDecimal("1000.0")) >= 0) {
            // Log
        }

        return returnedTransfer;
    }

    public Transfer updateTransferStatus(int transferId, TransferStatusUpdateDto statusUpdate, String username) {
        Transfer transfer = transferDao.findById(transferId);
        Account senderAccount = accountDao.getAccountByUsername(userDao.getUserById(transfer.getUserFrom()).getUsername());
        Account receiverAccount = accountDao.getAccountByUsername(userDao.getUserById(transfer.getUserTo()).getUsername());

        // Only Pending requests can be updated
        if (!transfer.getTransferStatus().equalsIgnoreCase("Pending")) {
            // throw new TransferException("Only pending transfers can be updated");
            // Only pending transfers can be updated
        }

        String newStatus = statusUpdate.getTransferStatus();

        if (newStatus.equalsIgnoreCase("Approved")) {
            // Cannot approve more than balance
            if (senderAccount.getBalance().compareTo(transfer.getAmount()) < 0) {
                // Log overdraft
                // throw insufficient funds
            }
            senderAccount.setBalance(senderAccount.getBalance().subtract(transfer.getAmount()));
            receiverAccount.setBalance(receiverAccount.getBalance().add(transfer.getAmount()));
        }

        return transferDao.updateStatus(transferId, statusUpdate, username);
    }
}
