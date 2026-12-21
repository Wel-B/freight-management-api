package com.backend.freight.application.order.dto;

import java.time.Instant;
import java.util.List;

public record ValidationErrorResponse(
		String error, List<FieldValidationErrorResponse> fields, Instant timestamp) {
}
