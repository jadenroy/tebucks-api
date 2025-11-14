package com.techelevator.tebucks.dao;

import com.techelevator.tebucks.exception.DaoException;
import com.techelevator.tebucks.model.NewTransferDto;
import com.techelevator.tebucks.model.Transfer;
import com.techelevator.tebucks.model.TransferStatusUpdateDto;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.CannotGetJdbcConnectionException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.rowset.SqlRowSet;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class JdbcTransferDao implements TransferDao {

    private final JdbcTemplate jdbcTemplate;

    public JdbcTransferDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Transfer findById(int id) {
        String sql = "SELECT transfer_id, sender_id, receiver_id, amount, transfer_type, transfer_status " +
                "FROM transfer WHERE transfer_id = ?";
        try {
            SqlRowSet rs = jdbcTemplate.queryForRowSet(sql, id);
            if (rs.next()) return mapRowToTransfer(rs);
        } catch (CannotGetJdbcConnectionException e) {
            throw new DaoException("Unable to connect to database", e);
        }
        return null;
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
            SqlRowSet rs = jdbcTemplate.queryForRowSet(sql, username, username);
            while (rs.next()) transfers.add(mapRowToTransfer(rs));
        } catch (CannotGetJdbcConnectionException e) {
            throw new DaoException("Unable to connect to database", e);
        }
        return transfers;
    }

    @Override
    public Transfer createTransfer(NewTransferDto dto, String username) {
        String sql = "INSERT INTO transfer (sender_id, receiver_id, amount, transfer_type, transfer_status) " +
                "VALUES (?, ?, ?, ?, ?) RETURNING transfer_id";
        String initialStatus = dto.getTransferType().equalsIgnoreCase("Send") ? "Approved" : "Pending";
        try {
            Integer transferId = jdbcTemplate.queryForObject(sql, Integer.class,
                    dto.getUserFrom(), dto.getUserTo(), dto.getAmount(), dto.getTransferType(), initialStatus);
            if (transferId != null) return findById(transferId);
        } catch (DataIntegrityViolationException e) {
            throw new DaoException("Data integrity violation", e);
        } catch (CannotGetJdbcConnectionException e) {
            throw new DaoException("Unable to connect to database", e);
        }
        return null;
    }

    @Override
    public Transfer updateStatus(int transferId, TransferStatusUpdateDto statusUpdate, String username) {
        String sql = "UPDATE transfer SET transfer_status = ? WHERE transfer_id = ? RETURNING transfer_id";
        try {
            Integer updatedId = jdbcTemplate.queryForObject(sql, Integer.class, statusUpdate.getTransferStatus(), transferId);
            if (updatedId != null) return findById(updatedId);
        } catch (DataIntegrityViolationException e) {
            throw new DaoException("Data integrity violation", e);
        } catch (CannotGetJdbcConnectionException e) {
            throw new DaoException("Unable to connect to database", e);
        }
        return null;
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
