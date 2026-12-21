package com.backend.freight.infrastructure.persistence.repository;

import java.time.Instant;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.backend.freight.domain.user.model.UserStatus;
import com.backend.freight.domain.user.model.Users;
import com.backend.freight.domain.user.repository.UserRepository;

public interface JpaUserRepository extends JpaRepository<Users, Long>, UserRepository {

	List<Users> findByStatusAndStatusChangedAtLessThanEqual(UserStatus status, Instant limitDate);

	@Override
	default List<Users> findInactiveUsers(Instant limitDate) {
		return findByStatusAndStatusChangedAtLessThanEqual(UserStatus.INACTIVE, limitDate);
	}

}
