package com.backend.freight.application.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserLoginAuthRequestDTO(

		@NotBlank(message = "Email não pode estar vazio")
		@Email(message = "Email inválido")
		@Size(max = 254, message = "Email demasiado longo")
		String email,

		@NotBlank(message = "Password não pode estar vazia")
		@Size(max = 72, message = "Password demasiado longa")
		String password) {

}
