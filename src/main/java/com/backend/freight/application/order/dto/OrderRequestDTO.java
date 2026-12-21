package com.backend.freight.application.order.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record OrderRequestDTO(

		@NotBlank(message = "A categoria é obrigatória")
		@Size(max = 100, message = "A categoria deve ter no máximo 100 caracteres")
		String category,

		@NotBlank(message = "O produto é obrigatório")
		@Size(max = 300, message = "O produto deve ter no máximo 300 caracteres")
		String product,

		@NotNull(message = "A quantidade é obrigatória")
		@Min(value = 1, message = "A quantidade deve ser pelo menos 1")
		@Max(value = 10000, message = "A quantidade é demasiado grande")
		Integer quantity,

		@NotBlank(message = "O link é obrigatório")
		@Size(max = 500, message = "O link deve ter no máximo 500 caracteres")
		@Pattern(regexp = "^https?://\\S+$", message = "O link deve começar por http:// ou https://")
		String link,

		@NotBlank(message = "O número de rastreio é obrigatório")
		@Size(max = 100, message = "O número de rastreio deve ter no máximo 100 caracteres")
		@Pattern(regexp = "^[A-Za-z0-9._\\-]+$", message = "O número de rastreio contém caracteres inválidos")
		String trackingNumber,

		@NotNull(message = "O valor declarado é obrigatório")
		@DecimalMin(value = "0.01", message = "O valor declarado deve ser maior que zero")
		@DecimalMax(value = "999999999999.99", message = "O valor declarado é demasiado grande")
		@Digits(integer = 12, fraction = 2, message = "O valor declarado deve ter no máximo 2 casas decimais")
		BigDecimal declaredAmount,

		@DecimalMin(value = "0.001", message = "O peso deve ser maior que zero")
		@DecimalMax(value = "99999.999", message = "O peso é demasiado grande")
		@Digits(integer = 5, fraction = 3, message = "O peso deve ter no máximo 3 casas decimais")
		BigDecimal declaredWeight) {

}
