package com.br.nfse.application.dto.validation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class BasicDataValidationDto {
    
    private String fieldPath; // Caminho base no frontend (ex: "dadosBasicos")
    
    @NotBlank(message = "Natureza da operaÃ§Ã£o Ã© obrigatÃ³ria")
    @Size(max = 200, message = "Natureza da operaÃ§Ã£o deve ter no mÃ¡ximo 200 caracteres")
    private String naturezaOperacao;
    
    @NotBlank(message = "CFOP Ã© obrigatÃ³rio")
    @Pattern(regexp = "\\d{4}", message = "CFOP deve ter exatamente 4 dÃ­gitos")
    private String cfop;
    
    @NotBlank(message = "Modal Ã© obrigatÃ³rio")
    @Pattern(regexp = "\\d{2}", message = "Modal deve ter exatamente 2 dÃ­gitos")
    private String modal;
    
    @Size(max = 200, message = "Produto predominante deve ter no mÃ¡ximo 200 caracteres")
    private String produtoPredominante;
    
    @Size(max = 100, message = "EspÃ©cie de volumes deve ter no mÃ¡ximo 100 caracteres")
    private String especieVolumes;
    
    @Size(max = 100, message = "Marca de volumes deve ter no mÃ¡ximo 100 caracteres")
    private String marcaVolumes;
    
    @Size(max = 1000, message = "ObservaÃ§Ãµes devem ter no mÃ¡ximo 1000 caracteres")
    private String observacoes;
}
