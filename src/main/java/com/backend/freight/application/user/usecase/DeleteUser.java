package com.backend.freight.application.user.usecase;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.backend.freight.domain.user.model.Users;
import com.backend.freight.domain.user.repository.UserRepository;

// Marca como eliminadas as contas inactivas há mais de 90 dias
@Service
public class DeleteUser {

	private static final Logger log = LoggerFactory.getLogger(DeleteUser.class);
	private static final Duration INACTIVITY_LIMIT = Duration.ofDays(90);

	private final UserRepository userRepository;

	public DeleteUser(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Transactional
	public void execute() {

		Instant limitDate = Instant.now().minus(INACTIVITY_LIMIT);

		List<Users> users = userRepository.findInactiveUsers(limitDate);

		for (Users user : users) {
			user.deleteUser();
			userRepository.save(user);
		}

		if (!users.isEmpty()) {
			log.info("Contas eliminadas por inactividade: {}", users.size());
		}
	}

}
