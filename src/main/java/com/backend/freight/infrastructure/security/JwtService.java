package com.backend.freight.infrastructure.security;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Service;

import com.backend.freight.config.JwtProperties;
import com.backend.freight.domain.user.model.Role;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

	private static final String ISSUER = "freight";
	private static final String ROLE_CLAIM = "role";

	public record TokenData(String email, Role role) {
	}

	private final SecretKey key;
	private final JwtParser parser;
	private final Duration ttl;

	public JwtService(JwtProperties props) {
		this.key = Keys.hmacShaKeyFor(props.secret().getBytes(StandardCharsets.UTF_8));
		this.parser = Jwts.parser().verifyWith(key).requireIssuer(ISSUER).build();
		this.ttl = Duration.ofMinutes(props.expirationMinutes());
	}

	public String generateToken(String email, Role role) {
		Date now = new Date();
		return Jwts.builder()
				.issuer(ISSUER)
				.subject(email)
				.claim(ROLE_CLAIM, role.name())
				.issuedAt(now)
				.expiration(new Date(now.getTime() + ttl.toMillis()))
				.signWith(key)
				.compact();
	}

	// valida assinatura, emissor e validade; lança JwtException se o token for inválido
	public TokenData parse(String token) {
		Claims claims = parser.parseSignedClaims(token).getPayload();
		String email = claims.getSubject();
		String role = claims.get(ROLE_CLAIM, String.class);
		if (email == null || role == null) {
			throw new io.jsonwebtoken.JwtException("Token sem dados obrigatórios");
		}
		return new TokenData(email, Role.valueOf(role));
	}

}
