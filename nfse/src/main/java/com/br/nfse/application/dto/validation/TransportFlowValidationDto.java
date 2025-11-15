package com.br.nfse.application.dto.validation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class TransportFlowValidationDto {
    
    private String fieldPath; // Caminho base no frontend (ex: "fluxos[0]")
    
    @NotBlank(message = "Ponto de origem Ã© obrigatÃ³rio")
    @Size(max = 100, message = "Ponto de origem deve ter no mÃ¡ximo 100 caracteres")
    private String pontoOrigem;
    
    @NotBlank(message = "Ponto de destino Ã© obrigatÃ³rio")
    @Size(max = 100, message = "Ponto de destino deve ter no mÃ¡ximo 100 caracteres")
    private String pontoDestino;
    
    @Size(max = 500, message = "ObservaÃ§Ãµes devem ter no mÃ¡ximo 500 caracteres")
    private String observacoes;
}
