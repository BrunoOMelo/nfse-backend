package com.br.nfse.shared.exception;

public class XmlParsingException extends DomainException {
    public XmlParsingException(String message) {
        super(message);
    }

    public XmlParsingException(String message, Throwable cause) {
        super(message, cause);
    }
}



