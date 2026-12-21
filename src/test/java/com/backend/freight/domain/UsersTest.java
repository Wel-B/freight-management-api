package com.backend.freight.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import com.backend.freight.domain.order.exception.BusinessException;
import com.backend.freight.domain.order.exception.InvalidStateException;
import com.backend.freight.domain.user.model.Role;
import com.backend.freight.domain.user.model.UserStatus;
import com.backend.freight.domain.user.model.Users;

class UsersTest {

	private Users user() {
		return new Users("Maria Silva", "923456789", "maria@test.local", "hash", Role.USER);
	}

	@Test
	void accountLifecycle() {
		Users user = user();
		assertThat(user.getStatus()).isEqualTo(UserStatus.ACTIVE);

		user.deactivateUser();
		assertThat(user.getStatus()).isEqualTo(UserStatus.INACTIVE);

		user.activateUser();
		assertThat(user.getStatus()).isEqualTo(UserStatus.ACTIVE);

		user.deactivateUser();
		user.deleteUser();
		assertThat(user.getStatus()).isEqualTo(UserStatus.DELETED);
	}

	@Test
	void activeAccountCannotBeDeleted() {
		assertThatThrownBy(() -> user().deleteUser()).isInstanceOf(InvalidStateException.class);
	}

	@Test
	void adminMayHaveNoPhoneButUserMayNot() {
		new Users("Administrador", null, "admin@test.local", "hash", Role.ADMIN);

		assertThatThrownBy(() -> new Users("Maria Silva", null, "maria@test.local", "hash", Role.USER))
				.isInstanceOf(BusinessException.class);
	}

}
