package com.backend.freight.application.user.mapper;

import org.springframework.stereotype.Component;

import com.backend.freight.application.user.dto.UserAuthResponseDTO;

@Component
public class UserMapper {

	public UserAuthResponseDTO toResponseDTO(String token) {
		return new UserAuthResponseDTO(token);
	}

}
