package com.example.bank.cucumber;

import com.example.bank.transfer.TransferRefusedException;
import com.example.bank.transfer.TransferService;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/** Transfers made by calling the service directly. */
public class TransferSteps {

    private final TransferService transferService;
    private final TransferContext context;

    public TransferSteps(TransferService transferService, TransferContext context) {
        this.transferService = transferService;
        this.context = context;
    }

    @When("{string} transfers {bigdecimal} to {string}")
    public void transfers(String sender, BigDecimal amount, String receiver) {
        try {
            context.transferMade(transferService.transfer(context.accountOf(sender), context.accountOf(receiver), amount));
        } catch (TransferRefusedException e) {
            context.refused(e);
        }
    }

    @Given("{string} has already sent {bigdecimal} to {string} today")
    public void hasAlreadySentToday(String sender, BigDecimal amount, String receiver) {
        transferService.transfer(context.accountOf(sender), context.accountOf(receiver), amount);
    }

    @When("{string} makes {int} transfers of {bigdecimal} to {string}")
    public void makesTransfersOf(String sender, int count, BigDecimal amount, String receiver) {
        for (int i = 0; i < count; i++) {
            context.transferMade(transferService.transfer(context.accountOf(sender), context.accountOf(receiver), amount));
        }
    }

    @Then("the transfer is accepted")
    public void theTransferIsAccepted() {
        assertThat(context.lastRefusal()).as("refusal").isEmpty();
        assertThat(context.lastTransfer()).as("transfer made").isPresent();
    }

    @Then("the transfer is refused with {string}")
    public void theTransferIsRefusedWith(String message) {
        assertThat(context.refusalMessage()).isEqualTo(message);
    }
}
