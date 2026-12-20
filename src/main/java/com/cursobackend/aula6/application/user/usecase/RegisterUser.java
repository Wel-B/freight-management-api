package com.cursobackend.aula6.application.user.usecase;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cursobackend.aula6.application.user.dto.UserAuthRequestDTO;
import com.cursobackend.aula6.domain.user.exception.DuplicateEmailException;
import com.cursobackend.aula6.domain.user.model.Role;
import com.cursobackend.aula6.domain.user.model.Users;
import com.cursobackend.aula6.domain.user.repository.UserRepository;
import com.cursobackend.aula6.util.Texts;

@Service
public class RegisterUser {

	private final UserRepository userRepository;
	private final PasswordEncoder encoder;
	
	public RegisterUser(UserRepository userRepository, PasswordEncoder encoder) {
		this.userRepository = userRepository;
		this.encoder = encoder;
	}
	
	public void execute(UserAuthRequestDTO request) {
		
		if (userRepository.findByEmail(request.email()).isPresent()) {
			throw new DuplicateEmailException("Email já cadastrado");
		}
		
		Users users = new Users(request.fullName(), request.phoneNumber(), request.email(), encoder.encode(request.password()), Role.USER);
		
		userRepository.save(users);
	}
	
	@Transactional
    public void createAdmin(String email, String password) {
        Users admin = new Users("Administrador", "", Texts.normalizeEmail(email), encoder.encode(password), Role.ADMIN);
        
        userRepository.save(admin);
    }
	
	public boolean hasAdmin() {
        return userRepository.existsByRole(Role.ADMIN);
    }
	
}
