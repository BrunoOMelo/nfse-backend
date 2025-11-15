package com.br.nfse.application.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class TaxDto {
    private String type;       // PIS, COFINS, INSS, IR, CSLL
    private BigDecimal baseAmount;
    private BigDecimal rate;
    private BigDecimal amount;
}



