package com.backend.freight.presentation.controller;

import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.backend.freight.application.user.dto.UserLoginAuthRequestDTO;
import com.backend.freight.application.user.usecase.ActivateUser;
import com.backend.freight.application.user.usecase.DeactivateUser;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/user")
public class UserController {

	private final DeactivateUser deactivateUser;
	private final ActivateUser activateUser;

	public UserController(DeactivateUser deactivateUser, ActivateUser activateUser) {
		this.deactivateUser = deactivateUser;
		this.activateUser = activateUser;
	}

	@PatchMapping("/deactivate")
	public void deactivate(@Valid @RequestBody UserLoginAuthRequestDTO request) {
		deactivateUser.execute(request);
	}

	@PatchMapping("/activate")
	public void activate(@Valid @RequestBody UserLoginAuthRequestDTO request) {
		activateUser.execute(request);
	}

}
