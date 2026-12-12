package com.example.bank.web;

import com.example.bank.account.AccountNotFoundException;
import com.example.bank.account.InvalidAmountException;
import com.example.bank.transfer.TransferRefusedException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Turns refusals into the error body API clients read: {"error": CODE, "message": text}. */
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(TransferRefusedException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    public ApiError refused(TransferRefusedException e) {
        return new ApiError(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(InvalidAmountException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError invalidAmount(InvalidAmountException e) {
        return new ApiError("INVALID_AMOUNT", e.getMessage());
    }

    @ExceptionHandler(AccountNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiError notFound(AccountNotFoundException e) {
        return new ApiError("ACCOUNT_NOT_FOUND", e.getMessage());
    }

    public record ApiError(String error, String message) {
    }
}
