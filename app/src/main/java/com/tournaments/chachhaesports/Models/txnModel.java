package com.tournaments.chachhaesports.Models;

public class txnModel {
    private String date;
    private String reason;
    private String amount;
    private String status;
    private String txnId;
    private String walletType;
    private long timestamp;

    public txnModel() {
    }

    public txnModel(String date, String reason, String amount, String txnId, String status) {
        this.date = date;
        this.reason = reason;
        this.amount = amount;
        this.txnId = txnId;
        this.status = status;
        this.timestamp = System.currentTimeMillis();
    }

    public txnModel(String date, String reason, String amount, String txnId, String status, String walletType, long timestamp) {
        this.date = date;
        this.reason = reason;
        this.amount = amount;
        this.txnId = txnId;
        this.status = status;
        this.walletType = walletType;
        this.timestamp = timestamp;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getWalletType() {
        return walletType;
    }

    public void setWalletType(String walletType) {
        this.walletType = walletType;
    }

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getId() {
        return txnId;
    }

    public void setId(String txnId) {
        this.txnId = txnId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
