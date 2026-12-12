package com.example.bank.transfer;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class TransferController {

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping("/transfers")
    @ResponseStatus(HttpStatus.CREATED)
    public Transfer transfer(@Valid @RequestBody TransferRequest request) {
        return transferService.transfer(request.fromAccount(), request.toAccount(), request.amount());
    }

    @GetMapping("/accounts/{id}/transfers")
    public List<Transfer> transfersOf(@PathVariable String id) {
        return transferService.transfersOf(id);
    }
}
