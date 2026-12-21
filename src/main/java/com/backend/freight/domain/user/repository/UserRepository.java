package com.backend.freight.domain.user.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import com.backend.freight.domain.user.model.Role;
import com.backend.freight.domain.user.model.UserStatus;
import com.backend.freight.domain.user.model.Users;

public interface UserRepository {

	Users save(Users users);

	Optional<Users> findById(Long id);

	Optional<Users> findByEmail(String email);

	List<Users> findByStatus(UserStatus status);

	boolean existsByRole(Role role);

	// contas inactivas desde antes da data limite
	List<Users> findInactiveUsers(Instant limitDate);

}
