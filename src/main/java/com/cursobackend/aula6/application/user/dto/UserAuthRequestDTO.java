package com.cursobackend.aula6.application.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserAuthRequestDTO (
		@NotBlank(message = "O nome completo é obrigatório")
		@Size(min = 3, max = 100, message = "O nome completo deve ter entre 3 e 100 caracteres")
		@Pattern(
		    regexp = "^[\\p{L}]+(?:[ '\\-][\\p{L}]+)*$",
		    message = "O nome completo contém caracteres inválidos"
		)
		String fullName,
		
		@NotBlank(message = "O número de telefone é obrigatório")
		@Pattern(regexp = "^9[0-9]{8}$", message ="O número de telefone deve ter 9 dígitos e começar por 9")
		String phoneNumber,
		
		@Email(message = "Email inválido")
		@NotBlank(message = "Email não pode estar vazio") 
		String email,
		
		@NotBlank(message = "Password não pode estar vazio")
		@Size(min = 6, message = "Password deve ter no mínimo 6 caracteres")
		String password) {

}
