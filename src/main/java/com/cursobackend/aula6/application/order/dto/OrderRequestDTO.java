package com.cursobackend.aula6.application.order.dto;

import java.math.BigDecimal;

public record OrderRequestDTO(
		String category,
		
		String product,
		
		int quantity,

		String link,

		String trackingNumber,
		
		BigDecimal declaredAmount,
		
		Double declaredWeight) {

}
