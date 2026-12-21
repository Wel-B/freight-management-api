package com.backend.freight.application.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserAuthRequestDTO(
		@NotBlank(message = "O nome completo é obrigatório")
		@Size(min = 3, max = 100, message = "O nome completo deve ter entre 3 e 100 caracteres")
		@Pattern(
				regexp = "^[\\p{L}]+(?:[ '\\-][\\p{L}]+)*$",
				message = "O nome completo contém caracteres inválidos")
		String fullName,

		@NotBlank(message = "O número de telefone é obrigatório")
		@Pattern(regexp = "^9[0-9]{8}$", message = "O número de telefone deve ter 9 dígitos e começar por 9")
		String phoneNumber,

		@NotBlank(message = "Email não pode estar vazio")
		@Email(message = "Email inválido")
		@Size(max = 254, message = "Email demasiado longo")
		String email,

		@NotBlank(message = "Password não pode estar vazia")
		@Size(min = 8, max = 72, message = "Password deve ter entre 8 e 72 caracteres")
		String password) {

}
