package com.example.bank.transfer;

import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Keeps transfers in memory, in the order they were made. */
@Repository
public class TransferRepository {

    private final List<Transfer> transfers = new CopyOnWriteArrayList<>();

    public Transfer save(Transfer transfer) {
        transfers.add(transfer);
        return transfer;
    }

    public List<Transfer> findByAccount(String accountId) {
        return transfers.stream()
                .filter(t -> t.fromAccount().equals(accountId) || t.toAccount().equals(accountId))
                .toList();
    }

    /** What the account has sent on the given day, in its own currency. */
    public BigDecimal totalSentOn(String accountId, LocalDate date) {
        return transfers.stream()
                .filter(t -> t.fromAccount().equals(accountId) && t.date().equals(date))
                .map(Transfer::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void deleteAll() {
        transfers.clear();
    }
}
