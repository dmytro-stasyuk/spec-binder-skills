package com.example.bank.transfer;

import com.example.bank.account.Account;
import com.example.bank.account.AccountService;
import com.example.bank.account.InvalidAmountException;
import com.example.bank.fx.ExchangeRateClient;
import com.example.bank.fx.ExchangeRateUnavailableException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class TransferService {

    private final AccountService accountService;
    private final TransferRepository transfers;
    private final ExchangeRateClient exchangeRates;
    private final Clock clock;

    public TransferService(AccountService accountService, TransferRepository transfers,
                           ExchangeRateClient exchangeRates, Clock clock) {
        this.accountService = accountService;
        this.transfers = transfers;
        this.exchangeRates = exchangeRates;
        this.clock = clock;
    }

    /**
     * Moves {@code amount}, in the sender's currency, from one account to the other, converting it when the
     * receiver's account is in another currency.
     *
     * @throws TransferRefusedException when the daily limit or the balance doesn't allow it, or there is no rate
     */
    public synchronized Transfer transfer(String fromId, String toId, BigDecimal amount) {
        if (amount.signum() <= 0) {
            throw new InvalidAmountException("A transfer must be a positive amount");
        }
        Account from = accountService.get(fromId);
        Account to = accountService.get(toId);
        LocalDate today = LocalDate.now(clock);

        BigDecimal leftToday = from.getDailyLimit().subtract(transfers.totalSentOn(fromId, today)).max(BigDecimal.ZERO);
        if (amount.compareTo(leftToday) > 0) {
            throw new TransferRefusedException("DAILY_LIMIT_EXCEEDED", "Daily limit of %s %s exceeded: %s %s left today"
                    .formatted(money(from.getDailyLimit()), from.getCurrency(), money(leftToday), from.getCurrency()));
        }
        if (amount.compareTo(from.getBalance()) > 0) {
            throw new TransferRefusedException("INSUFFICIENT_FUNDS", "Insufficient funds in account " + fromId);
        }

        BigDecimal converted = amount;
        if (!from.getCurrency().equals(to.getCurrency())) {
            try {
                BigDecimal rate = exchangeRates.rateBetween(from.getCurrency(), to.getCurrency());
                converted = amount.multiply(rate).setScale(2, RoundingMode.HALF_EVEN);
            } catch (ExchangeRateUnavailableException e) {
                throw new TransferRefusedException("EXCHANGE_RATE_UNAVAILABLE", e.getMessage());
            }
        }

        from.debit(amount);
        to.credit(converted);
        return transfers.save(new Transfer(UUID.randomUUID().toString(), fromId, toId, amount,
                from.getCurrency().getCurrencyCode(), converted, to.getCurrency().getCurrencyCode(), today,
                Transfer.Status.COMPLETED));
    }

    public List<Transfer> transfersOf(String accountId) {
        accountService.get(accountId);
        return transfers.findByAccount(accountId);
    }

    private static String money(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_EVEN).toPlainString();
    }
}
