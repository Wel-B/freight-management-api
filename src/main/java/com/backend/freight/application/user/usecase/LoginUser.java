package com.backend.freight.application.user.usecase;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.backend.freight.application.user.dto.UserAuthResponseDTO;
import com.backend.freight.application.user.dto.UserLoginAuthRequestDTO;
import com.backend.freight.application.user.mapper.UserMapper;
import com.backend.freight.domain.user.exception.InvalidCredentialsException;
import com.backend.freight.domain.user.model.UserStatus;
import com.backend.freight.domain.user.model.Users;
import com.backend.freight.domain.user.repository.UserRepository;
import com.backend.freight.infrastructure.security.JwtService;
import com.backend.freight.infrastructure.security.LoginThrottle;
import com.backend.freight.util.Texts;

@Service
public class LoginUser {

	private final UserRepository userRepository;
	private final UserMapper mapper;
	private final PasswordEncoder encoder;
	private final JwtService jwtService;
	private final LoginThrottle throttle;
	private final String dummyHash;

	public LoginUser(UserRepository userRepository, UserMapper mapper, PasswordEncoder encoder,
			JwtService jwtService, LoginThrottle throttle) {
		this.userRepository = userRepository;
		this.mapper = mapper;
		this.encoder = encoder;
		this.jwtService = jwtService;
		this.throttle = throttle;
		// hash falso para o tempo de resposta não revelar se o email existe
		this.dummyHash = encoder.encode("password-falsa-para-comparacao");
	}

	public UserAuthResponseDTO execute(UserLoginAuthRequestDTO request, String clientIp) {

		String email = Texts.normalizeEmail(request.email());
		String key = throttle.key(clientIp, email);

		throttle.checkAllowed(key);

		Users user = userRepository.findByEmail(email).orElse(null);

		String hash = user != null ? user.getPassword() : dummyHash;
		boolean passwordOk = encoder.matches(request.password(), hash);

		// contas inactivas podem entrar (para se reactivarem); contas eliminadas não
		if (user == null || !passwordOk || user.getStatus() == UserStatus.DELETED) {
			throttle.recordFailure(key);
			throw new InvalidCredentialsException("Email ou password inválidos");
		}

		throttle.recordSuccess(key);

		String token = jwtService.generateToken(user.getEmail(), user.getRole());

		return mapper.toResponseDTO(token);
	}

}
