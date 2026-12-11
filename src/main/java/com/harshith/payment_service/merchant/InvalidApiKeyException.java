package com.harshith.payment_service.merchant;

public class InvalidApiKeyException extends RuntimeException {
    public InvalidApiKeyException() {
        super("Invalid or missing API key");
    }
}