package com.br.nfse.application.exception;

public class BaseConfigurationNotFoundException extends RuntimeException {
    public BaseConfigurationNotFoundException(String message) {
        super(message);
    }
    
    public BaseConfigurationNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}

