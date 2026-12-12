package com.example.bank.transfer;

import com.example.bank.account.AccountRepository;
import com.example.bank.account.AccountService;
import com.example.bank.account.BankProperties;
import com.example.bank.fx.ExchangeRateUnavailableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Currency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TransferServiceTest {

    private static final Currency EUR = Currency.getInstance("EUR");
    private static final Currency GBP = Currency.getInstance("GBP");

    private final AccountService accountService =
            new AccountService(new AccountRepository(), new BankProperties(new BigDecimal("1000.00")));
    private final Clock clock = Clock.fixed(Instant.parse("2026-03-02T10:15:00Z"), ZoneOffset.UTC);
    private final TransferService transferService = new TransferService(accountService, new TransferRepository(),
            (from, to) -> {
                if (to.equals(GBP)) {
                    return new BigDecimal("0.8500");
                }
                throw new ExchangeRateUnavailableException(from, to, null);
            }, clock);

    @BeforeEach
    void openAccounts() {
        accountService.open("A-1", "Dana", EUR, new BigDecimal("1500.00"));
        accountService.open("B-1", "Eli", EUR, BigDecimal.ZERO);
        accountService.open("G-1", "Gwen", GBP, BigDecimal.ZERO);
    }

    @Test
    void transferIsDatedToday() {
        Transfer transfer = transferService.transfer("A-1", "B-1", new BigDecimal("10.00"));

        assertThat(transfer.date()).hasToString("2026-03-02");
        assertThat(transfer.status()).isEqualTo(Transfer.Status.COMPLETED);
    }

    @Test
    void dailyLimitCountsEverythingSentToday() {
        transferService.transfer("A-1", "B-1", new BigDecimal("700.00"));

        assertThatThrownBy(() -> transferService.transfer("A-1", "B-1", new BigDecimal("300.01")))
                .isInstanceOf(TransferRefusedException.class)
                .extracting("code").isEqualTo("DAILY_LIMIT_EXCEEDED");
    }

    @Test
    void foreignCurrencyAmountIsConvertedAtTheRate() {
        Transfer transfer = transferService.transfer("A-1", "G-1", new BigDecimal("100.00"));

        assertThat(transfer.convertedAmount()).isEqualByComparingTo("85.00");
        assertThat(accountService.get("G-1").getBalance()).isEqualByComparingTo("85.00");
    }

    @Test
    void nothingMovesWhenThereIsNoRate() {
        accountService.open("U-1", "Uma", Currency.getInstance("USD"), BigDecimal.ZERO);

        assertThatThrownBy(() -> transferService.transfer("A-1", "U-1", new BigDecimal("100.00")))
                .isInstanceOf(TransferRefusedException.class)
                .extracting("code").isEqualTo("EXCHANGE_RATE_UNAVAILABLE");
        assertThat(accountService.get("A-1").getBalance()).isEqualByComparingTo("1500.00");
    }
}
