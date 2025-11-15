package com.br.nfse.application.dto.validation;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ValidationResponseDto {
    
    private boolean valid;
    private List<ValidationErrorDto> errors;
    private String message;
    
    public static ValidationResponseDto success() {
        return new ValidationResponseDto(true, null, "ValidaÃ§Ã£o realizada com sucesso");
    }
    
    public static ValidationResponseDto error(List<ValidationErrorDto> errors) {
        return new ValidationResponseDto(false, errors, "Dados invÃ¡lidos encontrados");
    }
}
