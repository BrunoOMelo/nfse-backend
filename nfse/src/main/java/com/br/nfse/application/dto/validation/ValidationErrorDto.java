package com.br.nfse.application.dto.validation;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ValidationErrorDto {
    
    private String field; // Nome do campo (ex: "cnpj")
    private String message; // Mensagem de erro
    private String rejectedValue; // Valor rejeitado
    private String fieldPath; // Caminho completo do campo no frontend (ex: "emitente.cnpj")
    
    public ValidationErrorDto(String field, String message) {
        this.field = field;
        this.message = message;
        this.fieldPath = field;
    }
    
    public ValidationErrorDto(String field, String message, String rejectedValue) {
        this.field = field;
        this.message = message;
        this.rejectedValue = rejectedValue;
        this.fieldPath = field;
    }
    
    public ValidationErrorDto(String field, String message, String rejectedValue, String fieldPath) {
        this.field = field;
        this.message = message;
        this.rejectedValue = rejectedValue;
        this.fieldPath = fieldPath;
    }
}