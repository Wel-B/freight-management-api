package com.backend.freight.application.order.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderResponseDTO(
		Long id,
		String status,
		Instant creationDate,
		String slug,
		String category,
		String product,
		int quantity,
		String link,
		String trackingNumber,
		BigDecimal declaredAmount,
		BigDecimal declaredWeight,
		BigDecimal agtFee,
		BigDecimal amountToPay,
		boolean hasInvoice,
		Instant receivedAt,
		Instant sentAt,
		Instant deliveredAt) {

}
