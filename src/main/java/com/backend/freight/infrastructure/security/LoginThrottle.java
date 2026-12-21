package com.backend.freight.infrastructure.security;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.backend.freight.domain.user.exception.TooManyAttemptsException;

// Limita tentativas de login falhadas por IP + email (em memória, por instância)
@Component
public class LoginThrottle {

	private static final int MAX_FAILURES = 5;
	private static final Duration WINDOW = Duration.ofMinutes(15);

	private record Attempts(int failures, Instant windowStart) {
	}

	private final ConcurrentHashMap<String, Attempts> attempts = new ConcurrentHashMap<>();

	public String key(String ip, String email) {
		return ip + "|" + email;
	}

	public void checkAllowed(String key) {
		Attempts current = attempts.get(key);
		if (current != null && !expired(current) && current.failures() >= MAX_FAILURES) {
			throw new TooManyAttemptsException("Demasiadas tentativas. Tente novamente mais tarde.");
		}
	}

	public void recordFailure(String key) {
		attempts.compute(key, (k, current) -> {
			if (current == null || expired(current)) {
				return new Attempts(1, Instant.now());
			}
			return new Attempts(current.failures() + 1, current.windowStart());
		});
	}

	public void recordSuccess(String key) {
		attempts.remove(key);
	}

	private boolean expired(Attempts a) {
		return a.windowStart().plus(WINDOW).isBefore(Instant.now());
	}

	// remove entradas antigas para a memória não crescer
	@Scheduled(fixedDelay = 600_000)
	public void cleanup() {
		attempts.entrySet().removeIf(e -> expired(e.getValue()));
	}

}
