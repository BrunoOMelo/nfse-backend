package com.br.nfse.shared.exception;

import com.br.nfse.application.dto.validation.ValidationErrorDto;
import com.br.nfse.application.dto.validation.ValidationResponseDto;
import com.br.nfse.application.service.auth.AuthenticationException;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ErrorResponse> handleDomainException(DomainException ex) {
        log.warn("DomainException capturada: {}", ex.getMessage());
        ErrorResponse error = buildError(ex, ex.getMessage());
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(error);
    }

    @ExceptionHandler(XmlParsingException.class)
    public ResponseEntity<ErrorResponse> handleXmlParsingException(XmlParsingException ex) {
        log.error("XmlParsingException capturada: {}", ex.getMessage(), ex);
        ErrorResponse error = buildError(ex, ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthenticationException(AuthenticationException ex) {
        log.warn("AuthenticationException capturada: {}", ex.getMessage());
        ErrorResponse error = buildError(ex, ex.getMessage());
        return ResponseEntity.status(ex.status()).body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationResponseDto> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        log.warn("MethodArgumentNotValidException capturada: {}", ex.getMessage());
        
        // Tenta obter um contexto enviado pelo cliente (ex.: DTO.getFieldPath())
        String context = null;
        Object target = ex.getBindingResult() != null ? ex.getBindingResult().getTarget() : null;
        if (target != null) {
            try {
                var m = target.getClass().getMethod("getFieldPath");
                Object v = m.invoke(target);
                if (v instanceof String s && !s.isBlank()) {
                    context = s;
                }
            } catch (Exception ignore) {
                // Sem fieldPath no DTO; segue sem contexto
            }
        }

        List<ValidationErrorDto> errors = new ArrayList<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            String field = fieldError.getField();
            String fieldPath = (context == null || context.isBlank()) ? field : (context.endsWith(".") ? context + field : context + "." + field);

            errors.add(new ValidationErrorDto(
                field,
                fieldError.getDefaultMessage(),
                fieldError.getRejectedValue() != null ? String.valueOf(fieldError.getRejectedValue()) : null,
                fieldPath
            ));
        }
        
        ValidationResponseDto response = ValidationResponseDto.error(errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {
        log.error("Exception genÃ©rica capturada: {}", ex.getMessage(), ex);
        ErrorResponse error = buildError(ex, "Erro inesperado ao processar a requisiÃ§Ã£o");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    private ErrorResponse buildError(Throwable ex, String messagePtBr) {
        ErrorResponse error = new ErrorResponse();
        error.setMensagem(messagePtBr);
        StackTraceElement[] stack = ex.getStackTrace();
        if (stack != null && stack.length > 0) {
            StackTraceElement top = stack[0];
            error.setArquivo(top.getFileName());
            error.setLinha(top.getLineNumber());
            error.setMetodo(top.getClassName() + "." + top.getMethodName());
        }
        return error;
    }
}



