package com.tournaments.chachhaesports.Models;

public class txnModel {
    private String date = "N/A";
    private String reason = "Transaction";
    private String amount = "0";
    private String status = "success";
    private String txnId = "N/A";
    private String walletType = "";
    private String depositUsed = "0.0";
    private String winningUsed = "0.0";
    private String bonusUsed = "0.0";
    private long timestamp = System.currentTimeMillis();

    public txnModel() {
    }

    public txnModel(String date, String reason, String amount, String txnId, String status) {
        this.date = (date != null && !date.trim().isEmpty()) ? date : "N/A";
        this.reason = (reason != null && !reason.trim().isEmpty()) ? reason : "Transaction";
        this.amount = (amount != null && !amount.trim().isEmpty()) ? amount : "0";
        this.txnId = (txnId != null && !txnId.trim().isEmpty()) ? txnId : "N/A";
        this.status = (status != null && !status.trim().isEmpty()) ? status : "success";
        this.timestamp = System.currentTimeMillis();
    }

    public String getWalletType() {
        return walletType != null ? walletType : "";
    }

    public void setWalletType(String walletType) {
        this.walletType = walletType != null ? walletType : "";
    }

    public String getDepositUsed() {
        if (depositUsed != null && !depositUsed.trim().isEmpty() && !depositUsed.equals("0.0") && !depositUsed.equals("0")) {
            return depositUsed;
        }
        String r = reason != null ? reason.toLowerCase() : "";
        if (r.contains("add") || r.contains("deposit") || r.contains("join") || r.contains("entry")) {
            return amount != null ? amount : "0.0";
        }
        return "0.0";
    }

    public void setDepositUsed(String depositUsed) {
        this.depositUsed = (depositUsed != null && !depositUsed.trim().isEmpty()) ? depositUsed : "0.0";
    }

    public String getWinningUsed() {
        if (winningUsed != null && !winningUsed.trim().isEmpty() && !winningUsed.equals("0.0") && !winningUsed.equals("0")) {
            return winningUsed;
        }
        String r = reason != null ? reason.toLowerCase() : "";
        if (r.contains("won") || r.contains("winning") || r.contains("withdraw") || r.contains("refund")) {
            return amount != null ? amount : "0.0";
        }
        return "0.0";
    }

    public void setWinningUsed(String winningUsed) {
        this.winningUsed = (winningUsed != null && !winningUsed.trim().isEmpty()) ? winningUsed : "0.0";
    }

    public String getBonusUsed() {
        if (bonusUsed != null && !bonusUsed.trim().isEmpty() && !bonusUsed.equals("0.0") && !bonusUsed.equals("0")) {
            return bonusUsed;
        }
        String r = reason != null ? reason.toLowerCase() : "";
        if (r.contains("bonus") || r.contains("refer")) {
            return amount != null ? amount : "0.0";
        }
        return "0.0";
    }

    public void setBonusUsed(String bonusUsed) {
        this.bonusUsed = (bonusUsed != null && !bonusUsed.trim().isEmpty()) ? bonusUsed : "0.0";
    }

    public long getTimestamp() {
        return timestamp > 0 ? timestamp : System.currentTimeMillis();
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp > 0 ? timestamp : System.currentTimeMillis();
    }

    public String getAmount() {
        return amount != null && !amount.trim().isEmpty() ? amount : "0";
    }

    public void setAmount(String amount) {
        this.amount = (amount != null && !amount.trim().isEmpty()) ? amount : "0";
    }

    public String getDate() {
        return date != null && !date.trim().isEmpty() ? date : "N/A";
    }

    public void setDate(String date) {
        this.date = (date != null && !date.trim().isEmpty()) ? date : "N/A";
    }

    public String getReason() {
        return reason != null && !reason.trim().isEmpty() ? reason : "Transaction";
    }

    public void setReason(String reason) {
        this.reason = (reason != null && !reason.trim().isEmpty()) ? reason : "Transaction";
    }

    public String getId() {
        return txnId != null && !txnId.trim().isEmpty() ? txnId : "N/A";
    }

    public void setId(String txnId) {
        this.txnId = (txnId != null && !txnId.trim().isEmpty()) ? txnId : "N/A";
    }

    public String getStatus() {
        return status != null && !status.trim().isEmpty() ? status : "success";
    }

    public void setStatus(String status) {
        this.status = (status != null && !status.trim().isEmpty()) ? status : "success";
    }
}
