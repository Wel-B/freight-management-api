package com.backend.freight.application.user.usecase;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.backend.freight.application.user.dto.UserAuthRequestDTO;
import com.backend.freight.domain.user.exception.DuplicateEmailException;
import com.backend.freight.domain.user.model.Role;
import com.backend.freight.domain.user.model.Users;
import com.backend.freight.domain.user.repository.UserRepository;
import com.backend.freight.util.Texts;

@Service
public class RegisterUser {

	private final UserRepository userRepository;
	private final PasswordEncoder encoder;

	public RegisterUser(UserRepository userRepository, PasswordEncoder encoder) {
		this.userRepository = userRepository;
		this.encoder = encoder;
	}

	@Transactional
	public void execute(UserAuthRequestDTO request) {

		String email = Texts.normalizeEmail(request.email());

		if (userRepository.findByEmail(email).isPresent()) {
			throw new DuplicateEmailException("Email já registado");
		}

		Users users = new Users(request.fullName(), request.phoneNumber(), email,
				encoder.encode(request.password()), Role.USER);

		try {
			userRepository.save(users);
		} catch (DataIntegrityViolationException e) {
			// dois registos em simultâneo com o mesmo email
			throw new DuplicateEmailException("Email já registado");
		}
	}

	@Transactional
	public void createAdmin(String email, String password) {
		Users admin = new Users("Administrador", null, Texts.normalizeEmail(email),
				encoder.encode(password), Role.ADMIN);

		userRepository.save(admin);
	}

	@Transactional(readOnly = true)
	public boolean hasAdmin() {
		return userRepository.existsByRole(Role.ADMIN);
	}

}
