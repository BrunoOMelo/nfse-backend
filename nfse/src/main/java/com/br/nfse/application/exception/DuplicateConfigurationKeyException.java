package com.br.nfse.application.exception;

public class DuplicateConfigurationKeyException extends RuntimeException {
    public DuplicateConfigurationKeyException(String message) {
        super(message);
    }
    
    public DuplicateConfigurationKeyException(String message, Throwable cause) {
        super(message, cause);
    }
}

