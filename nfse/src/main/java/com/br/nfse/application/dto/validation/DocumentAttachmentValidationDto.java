package com.br.nfse.application.dto.validation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class DocumentAttachmentValidationDto {
    
    private String fieldPath; // Caminho base no frontend (ex: "documentos[0]")
    
    @NotBlank(message = "Tipo do documento Ã© obrigatÃ³rio")
    @Size(max = 20, message = "Tipo do documento deve ter no mÃ¡ximo 20 caracteres")
    private String tipoDocumento;
    
    @NotBlank(message = "Chave do documento Ã© obrigatÃ³ria")
    @Pattern(regexp = "\\d{44}", message = "Chave do documento deve ter exatamente 44 dÃ­gitos")
    private String chaveDocumento;
}
