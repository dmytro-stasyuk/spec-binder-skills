package com.example.bank.cucumber;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/** Steps that go through the REST API, with MockMvc. */
public class TransferApiSteps {

    private final MockMvc mockMvc;
    private final TransferContext context;

    public TransferApiSteps(MockMvc mockMvc, TransferContext context) {
        this.mockMvc = mockMvc;
        this.context = context;
    }

    @When("the client posts this transfer request:")
    public void theClientPostsThisTransferRequest(String requestBody) throws Exception {
        context.lastResponse(mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andReturn());
    }

    @When("the client requests the account {string}")
    public void theClientRequestsTheAccount(String accountId) throws Exception {
        context.lastResponse(mockMvc.perform(get("/accounts/{id}", accountId)).andReturn());
    }

    @When("the client requests the transfers of account {string}")
    public void theClientRequestsTheTransfersOfAccount(String accountId) throws Exception {
        context.lastResponse(mockMvc.perform(get("/accounts/{id}/transfers", accountId)).andReturn());
    }

    @Then("the API responds with status {int}")
    public void theApiRespondsWithStatus(int status) {
        assertThat(context.lastResponse().getResponse().getStatus()).as("HTTP status").isEqualTo(status);
    }

    @Then("the response body matches:")
    public void theResponseBodyMatches(String expectedJson) throws Exception {
        JSONAssert.assertEquals(expectedJson, context.lastResponseBody().orElseThrow(), JSONCompareMode.LENIENT);
    }

    @Then("the response lists {int} transfer(s)")
    public void theResponseListsTransfers(int count) {
        assertThat(context.lastResponseJson().size()).as("transfers listed").isEqualTo(count);
    }
}
