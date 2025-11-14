package com.techelevator.tebucks.services;

import com.techelevator.tebucks.dao.AccountDao;
import com.techelevator.tebucks.dao.TransferDao;
import com.techelevator.tebucks.dao.UserDao;
import com.techelevator.tebucks.exception.DaoException;
import com.techelevator.tebucks.model.*;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.List;

@Service
public class TransferService {

    private final TransferDao transferDao;
    private final UserDao userDao;
    private final AccountDao accountDao;

    private final String API_REST_URL = "https://tears.azurewebsites.net";
    private final RestClient restClient = RestClient.create(API_REST_URL);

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

        Transfer returnedTransfer = null;

        if (dto.getAmount().compareTo(BigDecimal.ZERO)  <= 0) {
            // Must be positive
            throw new DaoException("Transfer amount must be positive.");
        }

        if (dto.getUserFrom() == dto.getUserTo()) {
            // Cannot transfer to self
        }

        String type = dto.getTransferType();
        String status = type.equalsIgnoreCase("Send") ? "Approved" : "Pending";

        if (type.equalsIgnoreCase("Send") && senderAccount.getBalance().compareTo(dto.getAmount()) < 0) {
            // Insufficient funds
            throw new DaoException("Insufficient funds.");
        }

        returnedTransfer = transferDao.createTransfer(dto, username);

        if (status.equals("Approved")) {
            senderAccount.setBalance(senderAccount.getBalance().subtract(dto.getAmount()));
            receiverAccount.setBalance(receiverAccount.getBalance().add(dto.getAmount()));
        }

        if (dto.getAmount().compareTo(new BigDecimal("1000.0")) >= 0) {
            logTearsLargeTransfer(sender.getUsername(), receiver.getUsername(), dto.getAmount());
        }

        return returnedTransfer;
    }

    public Transfer updateTransferStatus(int transferId, TransferStatusUpdateDto statusUpdate, String username) {
        Transfer transfer = transferDao.findById(transferId);
        User sender = userDao.getUserById(transfer.getUserFrom());
        User receiver = userDao.getUserById(transfer.getUserTo());
        Account senderAccount = accountDao.getAccountByUsername(sender.getUsername());
        Account receiverAccount = accountDao.getAccountByUsername(receiver.getUsername());

        // Only Pending requests can be updated
        if (!transfer.getTransferStatus().equalsIgnoreCase("Pending")) {
             throw new DaoException("Only pending transfers can be updated");
            // Only pending transfers can be updated
        }

        String newStatus = statusUpdate.getTransferStatus();

        if (newStatus.equalsIgnoreCase("Approved")) {
            // Cannot approve more than balance
            if (senderAccount.getBalance().compareTo(transfer.getAmount()) < 0) {
                // Log overdraft
                // throw insufficient funds
                logTearsOverdraftAttempt(sender.getUsername(), receiver.getUsername(), transfer.getAmount());
                throw new DaoException("Insufficient funds.");
            }
            senderAccount.setBalance(senderAccount.getBalance().subtract(transfer.getAmount()));
            receiverAccount.setBalance(receiverAccount.getBalance().add(transfer.getAmount()));
        }

        return transferDao.updateStatus(transferId, statusUpdate, username);
    }

    private void logTearsLargeTransfer(String fromUsername, String toUsername, BigDecimal amount) {
        LogDto logDto = new LogDto();
        logDto.setDescription("Large transfer");
        logDto.setUsernameFrom(fromUsername);
        logDto.setUsernameTo(toUsername);
        logDto.setAmount(amount);

        restClient.post()
                .uri("/log")
                .contentType(MediaType.APPLICATION_JSON)
                .body(logDto)
                .retrieve()
                .toBodilessEntity();
    }

    private void logTearsOverdraftAttempt(String fromUsername, String toUsername, BigDecimal amount) {
        LogDto logDto = new LogDto();
        logDto.setDescription("Overdraft attempt");
        logDto.setUsernameFrom(fromUsername);
        logDto.setUsernameTo(toUsername);
        logDto.setAmount(amount);

        restClient.post()
                .uri("/log")
                .contentType(MediaType.APPLICATION_JSON)
                .body(logDto)
                .retrieve()
                .toBodilessEntity();
    }
}
