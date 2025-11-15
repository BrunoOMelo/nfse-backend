package com.br.nfse.application.dto.validation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ParticipantValidationDto {
    
    private String fieldPath; // Caminho base no frontend (ex: "emitente")
    
    @NotBlank(message = "Nome/RazÃ£o Social Ã© obrigatÃ³rio")
    @Size(max = 200, message = "Nome/RazÃ£o Social deve ter no mÃ¡ximo 200 caracteres")
    private String nomeRazaoSocial;
    
    @Pattern(regexp = "\\d{14}", message = "CNPJ deve ter exatamente 14 dÃ­gitos")
    private String cnpj;
    
    @Size(max = 20, message = "InscriÃ§Ã£o Estadual deve ter no mÃ¡ximo 20 caracteres")
    private String ie;
    
    @NotBlank(message = "Logradouro Ã© obrigatÃ³rio")
    @Size(max = 200, message = "Logradouro deve ter no mÃ¡ximo 200 caracteres")
    private String logradouro;
    
    @NotBlank(message = "NÃºmero Ã© obrigatÃ³rio")
    @Size(max = 20, message = "NÃºmero deve ter no mÃ¡ximo 20 caracteres")
    private String numero;
    
    @Size(max = 100, message = "Bairro deve ter no mÃ¡ximo 100 caracteres")
    private String bairro;
    
    @NotBlank(message = "MunicÃ­pio Ã© obrigatÃ³rio")
    @Size(max = 100, message = "MunicÃ­pio deve ter no mÃ¡ximo 100 caracteres")
    private String municipio;
    
    @NotBlank(message = "UF Ã© obrigatÃ³ria")
    @Pattern(regexp = "[A-Z]{2}", message = "UF deve ter exatamente 2 letras maiÃºsculas")
    private String uf;
    
    @Pattern(regexp = "\\d{8}", message = "CEP deve ter exatamente 8 dÃ­gitos")
    private String cep;
    
    @Size(max = 100, message = "Complemento deve ter no mÃ¡ximo 100 caracteres")
    private String complemento;
    
    @Size(max = 50, message = "Telefone deve ter no mÃ¡ximo 50 caracteres")
    private String telefone;
    
    @Size(max = 100, message = "Email deve ter no mÃ¡ximo 100 caracteres")
    private String email;
}

