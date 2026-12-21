package com.backend.freight.infrastructure.security;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import com.backend.freight.application.order.dto.ExceptionErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletResponse;

// Escreve erros de segurança no mesmo formato JSON do GlobalExceptionHandler
@Component
public class SecurityErrorWriter {

	private final ObjectMapper mapper;

	public SecurityErrorWriter(ObjectMapper mapper) {
		this.mapper = mapper;
	}

	public void write(HttpServletResponse response, int status, String error, String message) throws IOException {
		response.setStatus(status);
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.setCharacterEncoding(StandardCharsets.UTF_8.name());
		mapper.writeValue(response.getWriter(), new ExceptionErrorResponse(error, message, Instant.now()));
	}

}
