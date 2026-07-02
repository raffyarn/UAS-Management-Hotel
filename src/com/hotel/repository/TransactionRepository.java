package com.hotel.repository;

import com.hotel.model.Transaction;
import java.util.List;

public interface TransactionRepository {
    void saveTransaction(Transaction trans);
    List<Transaction> getTransactionHistory();
}