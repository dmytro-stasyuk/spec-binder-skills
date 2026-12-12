package com.example.bank.transfer;

/** A transfer the bank will not make. The code is what API clients branch on. */
public class TransferRefusedException extends RuntimeException {

    private final String code;

    public TransferRefusedException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
