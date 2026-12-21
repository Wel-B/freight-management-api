package com.backend.freight.application.user.usecase;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.backend.freight.application.user.dto.UserLoginAuthRequestDTO;
import com.backend.freight.domain.order.exception.ForbiddenActionException;
import com.backend.freight.domain.user.exception.InvalidCredentialsException;
import com.backend.freight.domain.user.exception.UserNotFoundException;
import com.backend.freight.domain.user.model.Users;
import com.backend.freight.domain.user.repository.UserRepository;
import com.backend.freight.infrastructure.security.CurrentUser;
import com.backend.freight.infrastructure.security.LoginThrottle;
import com.backend.freight.util.Texts;

@Service
public class DeactivateUser {

	private final UserRepository userRepository;
	private final PasswordEncoder encoder;
	private final CurrentUser currentUser;
	private final LoginThrottle throttle;

	public DeactivateUser(UserRepository userRepository, PasswordEncoder encoder,
			CurrentUser currentUser, LoginThrottle throttle) {
		this.userRepository = userRepository;
		this.encoder = encoder;
		this.currentUser = currentUser;
		this.throttle = throttle;
	}

	@Transactional
	public void execute(UserLoginAuthRequestDTO request) {

		String email = currentUser.email();

		// o utilizador só pode alterar a sua própria conta
		if (!email.equals(Texts.normalizeEmail(request.email()))) {
			throw new ForbiddenActionException("Só pode desactivar a sua própria conta");
		}

		String key = throttle.key("reauth", email);
		throttle.checkAllowed(key);

		Users users = userRepository.findByEmail(email)
				.orElseThrow(() -> new UserNotFoundException("Utilizador não encontrado"));

		if (!encoder.matches(request.password(), users.getPassword())) {
			throttle.recordFailure(key);
			throw new InvalidCredentialsException("Credenciais inválidas");
		}

		throttle.recordSuccess(key);

		users.deactivateUser();

		userRepository.save(users);
	}

}
