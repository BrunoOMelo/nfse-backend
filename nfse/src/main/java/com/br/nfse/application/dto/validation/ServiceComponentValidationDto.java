package com.br.nfse.application.dto.validation;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ServiceComponentValidationDto {
    
    private String fieldPath; // Caminho base no frontend (ex: "componentes[0]")
    
    @NotBlank(message = "Nome do componente Ã© obrigatÃ³rio")
    @Size(max = 200, message = "Nome do componente deve ter no mÃ¡ximo 200 caracteres")
    private String nomeComponente;
    
    @NotNull(message = "Valor do componente Ã© obrigatÃ³rio")
    @DecimalMin(value = "0.01", message = "Valor do componente deve ser maior que zero")
    @Digits(integer = 18, fraction = 2, message = "Valor do componente deve ter no mÃ¡ximo 18 dÃ­gitos inteiros e 2 decimais")
    private BigDecimal valorComponente;
    
    @Size(max = 500, message = "DescriÃ§Ã£o deve ter no mÃ¡ximo 500 caracteres")
    private String descricao;
}
