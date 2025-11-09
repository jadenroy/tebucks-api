package com.techelevator.tebucks.controller;

import com.techelevator.tebucks.dao.TransferDao;
import com.techelevator.tebucks.model.NewTransferDto;
import com.techelevator.tebucks.model.Transfer;
import com.techelevator.tebucks.model.TransferStatusUpdateDto;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@PreAuthorize("isAuthenticated()")
@RequestMapping("/api/transfers")
public class TransferController {

    private final TransferDao transferDao;

    public TransferController(TransferDao transferDao) {
        this.transferDao = transferDao;
    }

    /**
     * Get a specific transfer by its ID.
     */
    @GetMapping("/{id}")
    public Transfer getTransferById(@PathVariable int id) {
        // Carson will implement findById() in TransferDao
        return transferDao.findById(id);
    }

    /**
     * Create a new transfer (Send or Request).
     */
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public Transfer createTransfer(@RequestBody NewTransferDto newTransferDto, Principal principal) {
        // The type determines if it's a send or request transfer.
        // Carson will handle logic in TransferDao/Service later.
        return transferDao.createTransfer(newTransferDto, principal.getName());
    }

    /**
     * Update the status of a transfer (Approve/Reject).
     */
    @PutMapping("/{id}/status")
    public Transfer updateTransferStatus(@PathVariable int id,
                                         @RequestBody TransferStatusUpdateDto statusDto,
                                         Principal principal) {
        // Carson will implement updateStatus() in TransferDao
        return transferDao.updateStatus(id, statusDto, principal.getName());
    }
}
