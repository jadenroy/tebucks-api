package com.techelevator.tebucks.dao;

import com.techelevator.tebucks.model.NewTransferDto;
import com.techelevator.tebucks.model.Transfer;
import com.techelevator.tebucks.model.TransferStatusUpdateDto;
import java.util.List;

public interface TransferDao {

    Transfer findById(int transferId);

    Transfer createTransfer(NewTransferDto newTransfer, String username);

    Transfer updateStatus(int transferId, TransferStatusUpdateDto statusUpdate, String username);

    List<Transfer> getTransfersByUsername(String username);
}
