package com.techelevator.tebucks.model;

import java.math.BigDecimal;

public class Transfer {
    private int transferId;
    private String transferType;    // Send or Request
    private String transferStatus;  // Pending, Approved, or Rejected
    private int userFrom;
    private int userTo;
    private BigDecimal amount;

    public int getTransferId() { return transferId; }
    public void setTransferId(int transferId) { this.transferId = transferId; }

    public String getTransferType() { return transferType; }
    public void setTransferType(String transferType) { this.transferType = transferType; }

    public String getTransferStatus() { return transferStatus; }
    public void setTransferStatus(String transferStatus) { this.transferStatus = transferStatus; }

    public int getUserFrom() { return userFrom; }
    public void setUserFrom(int userFrom) { this.userFrom = userFrom; }

    public int getUserTo() { return userTo; }
    public void setUserTo(int userTo) { this.userTo = userTo; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}