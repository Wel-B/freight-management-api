package com.backend.freight.infrastructure.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

	private final JwtService jwtService;
	private final SecurityErrorWriter errors;

	public SecurityConfig(JwtService jwtService, SecurityErrorWriter errors) {
		this.jwtService = jwtService;
		this.errors = errors;
	}

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

		http
		// API sem sessão e sem cookies: o CSRF não se aplica
		.csrf(AbstractHttpConfigurer::disable)
		.formLogin(AbstractHttpConfigurer::disable)
		.httpBasic(AbstractHttpConfigurer::disable)
		.logout(AbstractHttpConfigurer::disable)
		.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
		.headers(headers -> headers
				.frameOptions(frame -> frame.deny())
				.contentSecurityPolicy(csp -> csp.policyDirectives("default-src 'none'; frame-ancestors 'none'")))
		.authorizeHttpRequests(auth -> auth
				.requestMatchers(HttpMethod.POST, "/auth/register", "/auth/login").permitAll()
				.requestMatchers(HttpMethod.GET, "/actuator/health", "/actuator/health/**").permitAll()
				.anyRequest().authenticated())
		.exceptionHandling(ex -> ex
				.authenticationEntryPoint((request, response, authException) -> {
					response.setHeader("WWW-Authenticate", "Bearer");
					errors.write(response, HttpServletResponse.SC_UNAUTHORIZED,
							"UNAUTHORIZED", "Autenticação necessária");
				})
				.accessDeniedHandler((request, response, accessDeniedException) ->
						errors.write(response, HttpServletResponse.SC_FORBIDDEN,
								"ACCESS_DENIED", "Sem permissão")))
		.addFilterBefore(new JwtAuthFilter(jwtService, errors), UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder(12);
	}

}
