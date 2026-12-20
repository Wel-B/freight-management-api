package com.cursobackend.aula6.domain.user.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import com.cursobackend.aula6.domain.user.model.Role;
import com.cursobackend.aula6.domain.user.model.UserStatus;
import com.cursobackend.aula6.domain.user.model.Users;

public interface UserRepository {

	Users save(Users users);
	
	Optional<Users> findById(Long id);
	
	Optional<Users> findByEmail(String email);
	
	List<Users> findByStatus(UserStatus status);
	
	boolean existsByRole(Role role);
	
	List<Users> findAll();
	
	List<Users> findInactiveUsers(LocalDateTime limitDate);
	
}
