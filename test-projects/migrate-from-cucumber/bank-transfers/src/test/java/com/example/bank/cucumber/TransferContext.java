package com.example.bank.cucumber;

import com.example.bank.transfer.Transfer;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.spring.ScenarioScope;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.test.web.servlet.MvcResult;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * What one scenario has done so far, shared by the step classes: whose account is whose, the transfers made, the
 * last refusal and the last HTTP response. A new one is made for every scenario.
 */
@Component
@ScenarioScope
public class TransferContext {

    private static final Logger log = LoggerFactory.getLogger(TransferContext.class);

    private final ObjectMapper objectMapper;
    private final Map<String, String> accountsByHolder = new HashMap<>();
    private final List<Transfer> transfers = new ArrayList<>();
    private RuntimeException lastRefusal;
    private MvcResult lastResponse;

    public TransferContext(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void rememberAccount(String holder, String accountId) {
        accountsByHolder.put(holder, accountId);
    }

    public String accountOf(String holder) {
        String accountId = accountsByHolder.get(holder);
        if (accountId == null) {
            throw new IllegalStateException("No account of " + holder + " was set up in this scenario");
        }
        return accountId;
    }

    public void transferMade(Transfer transfer) {
        transfers.add(transfer);
        lastRefusal = null;
    }

    public void refused(RuntimeException refusal) {
        lastRefusal = refusal;
    }

    public Optional<Transfer> lastTransfer() {
        return transfers.isEmpty() ? Optional.empty() : Optional.of(transfers.getLast());
    }

    public Optional<RuntimeException> lastRefusal() {
        return Optional.ofNullable(lastRefusal);
    }

    /** The message of the last refusal, whether the service threw it or the API answered with it. */
    public String refusalMessage() {
        if (lastRefusal != null) {
            return lastRefusal.getMessage();
        }
        if (lastResponse != null) {
            return lastResponseJson().path("message").asText();
        }
        throw new IllegalStateException("Nothing was refused in this scenario");
    }

    public void lastResponse(MvcResult response) {
        this.lastResponse = response;
    }

    public MvcResult lastResponse() {
        if (lastResponse == null) {
            throw new IllegalStateException("No request was sent to the API in this scenario");
        }
        return lastResponse;
    }

    public Optional<String> lastResponseBody() {
        if (lastResponse == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(lastResponse.getResponse().getContentAsString());
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        }
    }

    public JsonNode lastResponseJson() {
        try {
            return objectMapper.readTree(lastResponseBody().orElseThrow(
                    () -> new IllegalStateException("No request was sent to the API in this scenario")));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("The last response is not JSON", e);
        }
    }

    @PreDestroy
    void discard() {
        log.debug("Scenario over: {} transfer(s) made, last refusal: {}", transfers.size(),
                lastRefusal == null ? "none" : lastRefusal.getMessage());
        accountsByHolder.clear();
        transfers.clear();
        lastRefusal = null;
        lastResponse = null;
    }
}
