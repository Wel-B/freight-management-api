package com.backend.freight.infrastructure.security;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Não é um @Component de propósito: só é registado na cadeia do SecurityConfig
public class JwtAuthFilter extends OncePerRequestFilter {

	private static final String BEARER = "Bearer ";

	private final JwtService jwtService;
	private final SecurityErrorWriter errors;

	public JwtAuthFilter(JwtService jwtService, SecurityErrorWriter errors) {
		this.jwtService = jwtService;
		this.errors = errors;
	}

	// as rotas públicas ignoram o token, mesmo que o cliente envie um expirado
	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		String path = request.getRequestURI().substring(request.getContextPath().length());
		return path.equals("/auth/login") || path.equals("/auth/register");
	}

	@Override
	protected void doFilterInternal(
			HttpServletRequest request,
			HttpServletResponse response,
			FilterChain filterChain) throws ServletException, IOException {

		String header = request.getHeader("Authorization");

		if (header != null && header.startsWith(BEARER)) {

			String token = header.substring(BEARER.length()).trim();

			try {
				JwtService.TokenData data = jwtService.parse(token);

				UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
						data.email(),
						null,
						List.of(new SimpleGrantedAuthority("ROLE_" + data.role().name())));

				SecurityContextHolder.getContext().setAuthentication(auth);

			} catch (ExpiredJwtException e) {
				reject(response, "TOKEN_EXPIRED", "Token expirado");
				return;
			} catch (JwtException | IllegalArgumentException e) {
				reject(response, "INVALID_TOKEN", "Token inválido");
				return;
			}
		}

		filterChain.doFilter(request, response);
	}

	private void reject(HttpServletResponse response, String code, String message) throws IOException {
		SecurityContextHolder.clearContext();
		errors.write(response, HttpServletResponse.SC_UNAUTHORIZED, code, message);
	}

}
