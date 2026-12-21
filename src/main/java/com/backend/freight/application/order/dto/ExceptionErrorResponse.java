package com.backend.freight.application.order.dto;

import java.time.Instant;

public record ExceptionErrorResponse(String error, String message, Instant timestamp) {

}
