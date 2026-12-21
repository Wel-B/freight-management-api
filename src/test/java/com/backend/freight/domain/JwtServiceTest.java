package com.backend.freight.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import com.backend.freight.config.JwtProperties;
import com.backend.freight.domain.user.model.Role;
import com.backend.freight.infrastructure.security.JwtService;

import io.jsonwebtoken.JwtException;

class JwtServiceTest {

	private static final String SECRET = "0123456789-0123456789-0123456789-abcdef";

	private JwtService service(String secret) {
		return new JwtService(new JwtProperties(secret, 5));
	}

	@Test
	void roundTripKeepsEmailAndRole() {
		JwtService service = service(SECRET);

		JwtService.TokenData data = service.parse(service.generateToken("a@b.com", Role.ADMIN));

		assertThat(data.email()).isEqualTo("a@b.com");
		assertThat(data.role()).isEqualTo(Role.ADMIN);
	}

	@Test
	void rejectsTokenSignedWithAnotherSecret() {
		String token = service("outro-segredo-0123456789-0123456789-xyz").generateToken("a@b.com", Role.USER);

		assertThatThrownBy(() -> service(SECRET).parse(token)).isInstanceOf(JwtException.class);
	}

	@Test
	void rejectsTamperedToken() {
		JwtService service = service(SECRET);
		String token = service.generateToken("a@b.com", Role.USER);
		String tampered = token.substring(0, token.length() - 3) + (token.endsWith("AAA") ? "BBB" : "AAA");

		assertThatThrownBy(() -> service.parse(tampered)).isInstanceOf(JwtException.class);
	}

}
