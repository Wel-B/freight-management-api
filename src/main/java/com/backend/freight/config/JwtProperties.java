package com.backend.freight.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// a aplicação não arranca sem um segredo JWT com pelo menos 32 caracteres
@Validated
@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(
		@NotBlank(message = "Defina JWT_SECRET")
		@Size(min = 32, message = "JWT_SECRET deve ter no mínimo 32 caracteres")
		String secret,

		@DefaultValue("60")
		@Min(1)
		long expirationMinutes) {
}
