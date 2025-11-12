package com.techelevator.tebucks.dao;

import com.techelevator.tebucks.exception.DaoException;
import com.techelevator.tebucks.model.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.CannotGetJdbcConnectionException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.rowset.SqlRowSet;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
public class JdbcTransferDao implements TransferDao {

    private final JdbcTemplate jdbcTemplate;
    private final AccountDao accountDao;

    public JdbcTransferDao(JdbcTemplate jdbcTemplate, AccountDao accountDao) {
        this.jdbcTemplate = jdbcTemplate;
        this.accountDao = accountDao;
    }

    @Override
    public Transfer createTransfer(NewTransferDto newTransfer, String username) {
        validateTransfer(newTransfer);

        String initialStatus = newTransfer.getTransferType().equalsIgnoreCase("Send")
                ? "Approved" : "Pending";

        int newId;
        String sql = "INSERT INTO transfer (sender_id, receiver_id, amount, transfer_type, transfer_status) " +
                     "VALUES (?, ?, ?, ?, ?) RETURNING transfer_id";
        try {
            newId = jdbcTemplate.queryForObject(sql, int.class,
                    newTransfer.getUserFrom(),
                    newTransfer.getUserTo(),
                    newTransfer.getAmount(),
                    newTransfer.getTransferType(),
                    initialStatus);
        } catch (CannotGetJdbcConnectionException e) {
            throw new DaoException("Unable to connect to database", e);
        } catch (DataIntegrityViolationException e) {
            throw new DaoException("Data integrity violation", e);
        }

        if (initialStatus.equals("Approved")) {
            processSendTransfer(newTransfer);
        }

        return findById(newId);
    }

    private void processSendTransfer(NewTransferDto transfer) {
        Account sender = accountDao.getAccountById(transfer.getUserFrom());
        Account receiver = accountDao.getAccountById(transfer.getUserTo());
        BigDecimal amount = transfer.getAmount();

        if (sender.getBalance().compareTo(amount) < 0) {
            throw new DaoException("Insufficient funds for transfer.");
        }

        accountDao.updateBalance(sender.getUserId(), sender.getBalance().subtract(amount));
        accountDao.updateBalance(receiver.getUserId(), receiver.getBalance().add(amount));
    }

    private void validateTransfer(NewTransferDto transfer) {
        if (transfer.getUserFrom() == transfer.getUserTo()) {
            throw new DaoException("Cannot transfer to yourself.");
        }
        if (transfer.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new DaoException("Transfer amount must be greater than zero.");
        }
    }

    @Override
    public Transfer findById(int transferId) {
        Transfer transfer = null;
        String sql = "SELECT transfer_id, sender_id, receiver_id, amount, transfer_type, transfer_status " +
                     "FROM transfer WHERE transfer_id = ?";
        try {
            SqlRowSet results = jdbcTemplate.queryForRowSet(sql, transferId);
            if (results.next()) {
                transfer = mapRowToTransfer(results);
            }
        } catch (CannotGetJdbcConnectionException e) {
            throw new DaoException("Unable to connect to database", e);
        }
        return transfer;
    }

    @Override
    public Transfer updateStatus(int transferId, TransferStatusUpdateDto statusUpdate, String username) {
        Transfer transfer = findById(transferId);
        if (transfer == null) {
            throw new DaoException("Transfer not found.");
        }

        String sql = "UPDATE transfer SET transfer_status = ? WHERE transfer_id = ?";
        try {
            jdbcTemplate.update(sql, statusUpdate.getTransferStatus(), transferId);

            if (statusUpdate.getTransferStatus().equalsIgnoreCase("Approved")) {
                NewTransferDto dto = new NewTransferDto();
                dto.setUserFrom(transfer.getUserFrom());
                dto.setUserTo(transfer.getUserTo());
                dto.setAmount(transfer.getAmount());
                processSendTransfer(dto);
            }

            return findById(transferId);
        } catch (CannotGetJdbcConnectionException e) {
            throw new DaoException("Unable to connect to database", e);
        }
    }

    @Override
    public List<Transfer> getTransfersByUsername(String username) {
        List<Transfer> transfers = new ArrayList<>();
        String sql = "SELECT t.transfer_id, t.sender_id, t.receiver_id, t.amount, t.transfer_type, t.transfer_status " +
                     "FROM transfer t " +
                     "JOIN tebucks_user su ON t.sender_id = su.user_id " +
                     "JOIN tebucks_user ru ON t.receiver_id = ru.user_id " +
                     "WHERE su.username = ? OR ru.username = ?";
        try {
            SqlRowSet results = jdbcTemplate.queryForRowSet(sql, username, username);
            while (results.next()) {
                transfers.add(mapRowToTransfer(results));
            }
        } catch (CannotGetJdbcConnectionException e) {
            throw new DaoException("Unable to connect to database", e);
        }
        return transfers;
    }

    private Transfer mapRowToTransfer(SqlRowSet rs) {
        Transfer transfer = new Transfer();
        transfer.setTransferId(rs.getInt("transfer_id"));
        transfer.setUserFrom(rs.getInt("sender_id"));
        transfer.setUserTo(rs.getInt("receiver_id"));
        transfer.setAmount(rs.getBigDecimal("amount"));
        transfer.setTransferType(rs.getString("transfer_type"));
        transfer.setTransferStatus(rs.getString("transfer_status"));
        return transfer;
    }
}
