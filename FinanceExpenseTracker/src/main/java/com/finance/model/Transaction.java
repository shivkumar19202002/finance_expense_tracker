
package com.finance.model;

import java.math.BigDecimal;
import java.sql.Date;

public class Transaction {

    private int transactionId;
    private String transactionType;
    private String category;
    private BigDecimal amount;
    private String description;
    private Date transactionDate;

    public Transaction() {
    }

    public Transaction(int transactionId, String transactionType,
                       String category, BigDecimal amount,
                       String description, Date transactionDate) {

        this.transactionId = transactionId;
        this.transactionType = transactionType;
        this.category = category;
        this.amount = amount;
        this.description = description;
        this.transactionDate = transactionDate;
    }

    public int getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(int transactionId) {
        this.transactionId = transactionId;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Date getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(Date transactionDate) {
        this.transactionDate = transactionDate;
    }
}
