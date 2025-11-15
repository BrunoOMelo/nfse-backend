package com.br.nfse.infrastructure.focusnfe.exception;

public class FocusCredentialsNotConfiguredException extends RuntimeException {

    public FocusCredentialsNotConfiguredException(String message) {
        super(message);
    }

    public FocusCredentialsNotConfiguredException(String message, Throwable cause) {
        super(message, cause);
    }
}
