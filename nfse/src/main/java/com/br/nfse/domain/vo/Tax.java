package com.br.nfse.domain.vo;

import jakarta.persistence.Embeddable;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Embeddable
@Getter
@Setter
public class Tax {

	@Enumerated(EnumType.STRING)
	private TaxType type;

	@DecimalMin(value = "0.00", message = "Valor de tributo nÃ£o pode ser negativo")
	@Digits(integer = 18, fraction = 2)
	private BigDecimal baseAmount;

	@DecimalMin(value = "0.0000", message = "AlÃ­quota nÃ£o pode ser negativa")
	@Digits(integer = 10, fraction = 4)
	private BigDecimal rate;

	@DecimalMin(value = "0.00", message = "Valor de tributo nÃ£o pode ser negativo")
	@Digits(integer = 18, fraction = 2)
	private BigDecimal amount;
}



