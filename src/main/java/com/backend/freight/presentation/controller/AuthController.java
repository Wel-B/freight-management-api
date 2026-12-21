package com.backend.freight.presentation.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.backend.freight.application.user.dto.UserAuthRequestDTO;
import com.backend.freight.application.user.dto.UserAuthResponseDTO;
import com.backend.freight.application.user.dto.UserLoginAuthRequestDTO;
import com.backend.freight.application.user.usecase.LoginUser;
import com.backend.freight.application.user.usecase.RegisterUser;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class AuthController {

	private final RegisterUser registerUser;
	private final LoginUser loginUser;

	public AuthController(RegisterUser registerUser, LoginUser loginUser) {
		this.loginUser = loginUser;
		this.registerUser = registerUser;
	}

	@PostMapping("/register")
	@ResponseStatus(HttpStatus.CREATED)
	public void register(@Valid @RequestBody UserAuthRequestDTO request) {
		registerUser.execute(request);
	}

	@PostMapping("/login")
	public ResponseEntity<UserAuthResponseDTO> login(
			@Valid @RequestBody UserLoginAuthRequestDTO request,
			HttpServletRequest http) {

		return ResponseEntity.ok(loginUser.execute(request, http.getRemoteAddr()));
	}

	// o token é descartado no cliente; o JWT é stateless
	@PostMapping("/logout")
	public ResponseEntity<Void> logout() {
		return ResponseEntity.noContent().build();
	}

}
