package com.techelevator.tebucks.model;

public class TransferStatusUpdateDto {
    private String transferStatus; // Pending, Approved, or Rejected

    public String getTransferStatus() { return transferStatus; }
    public void setTransferStatus(String transferStatus) { this.transferStatus = transferStatus; }
}
