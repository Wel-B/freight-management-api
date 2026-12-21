package com.backend.freight.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.backend.freight.application.user.usecase.RegisterUser;
import com.backend.freight.util.Texts;

// Cria o primeiro administrador a partir de APP_ADMIN_EMAIL e APP_ADMIN_PASSWORD
@Component
public class AdminBootstrap implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);

	private final RegisterUser register;
	private final AppProperties props;

	public AdminBootstrap(RegisterUser register, AppProperties props) {
		this.register = register;
		this.props = props;
	}

	@Override
	public void run(ApplicationArguments args) {
		if (register.hasAdmin()) {
			return;
		}
		String email = Texts.normalizeEmail(props.admin().email());
		String password = props.admin().password();
		if (email.isBlank() || password == null || password.isBlank()) {
			log.warn("Não existe administrador. Defina APP_ADMIN_EMAIL e APP_ADMIN_PASSWORD e reinicie.");
			return;
		}
		if (!email.contains("@") || password.length() < 12 || password.length() > 72) {
			log.error("APP_ADMIN_EMAIL inválido ou APP_ADMIN_PASSWORD fora de 12 a 72 caracteres. Administrador não criado.");
			return;
		}
		register.createAdmin(email, password);
		log.info("Administrador criado: {}", email);
	}
}
