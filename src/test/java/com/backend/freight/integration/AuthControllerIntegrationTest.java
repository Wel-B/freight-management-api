package com.backend.freight.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.backend.freight.support.IntegrationTestSupport;

class AuthControllerIntegrationTest extends IntegrationTestSupport {

	private String credentials(String email, String password) {
		return """
				{"email":"%s","password":"%s"}
				""".formatted(email, password);
	}

	@Test
	void registersAndLogsIn() throws Exception {
		String email = uniqueEmail();
		register(email);

		String token = login(email, PASSWORD);

		org.junit.jupiter.api.Assertions.assertFalse(token.isBlank());
	}

	@Test
	void rejectsDuplicateEmailIgnoringCase() throws Exception {
		String email = uniqueEmail();
		register(email);

		String json = """
				{"fullName":"Outra Pessoa","phoneNumber":"923456789","email":"%s","password":"%s"}
				""".formatted(email.toUpperCase(), PASSWORD);

		mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.error").value("DUPLICATED_EMAIL"));
	}

	@Test
	void rejectsWeakPassword() throws Exception {
		String json = """
				{"fullName":"Maria Silva","phoneNumber":"923456789","email":"%s","password":"123"}
				""".formatted(uniqueEmail());

		mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));
	}

	@Test
	void loginDoesNotRevealWhetherEmailExists() throws Exception {
		String email = uniqueEmail();
		register(email);

		mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content(credentials(email, "password-errada")))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("Email ou password inválidos"));

		mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content(credentials(uniqueEmail(), "password-errada")))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("Email ou password inválidos"));
	}

	@Test
	void blocksLoginAfterTooManyFailures() throws Exception {
		String email = uniqueEmail();
		register(email);

		for (int i = 0; i < 5; i++) {
			mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
					.content(credentials(email, "password-errada")))
					.andExpect(status().isUnauthorized());
		}

		mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content(credentials(email, PASSWORD)))
				.andExpect(status().isTooManyRequests());
	}

	@Test
	void protectedRouteNeedsValidToken() throws Exception {
		mockMvc.perform(get("/order/status").param("status", "WAITING_PRODUCT"))
				.andExpect(status().isUnauthorized());

		mockMvc.perform(get("/order/status").param("status", "WAITING_PRODUCT")
				.header("Authorization", "Bearer token.invalido.aqui"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.error").value("INVALID_TOKEN"));
	}

	@Test
	void deactivatedAccountCannotCreateOrdersUntilReactivated() throws Exception {
		String email = uniqueEmail();
		register(email);
		String token = login(email, PASSWORD);

		mockMvc.perform(patch("/user/deactivate")
				.header("Authorization", bearer(token))
				.contentType(MediaType.APPLICATION_JSON)
				.content(credentials(email, PASSWORD)))
				.andExpect(status().isOk());

		createOrder(token, null).andExpect(status().isConflict());

		mockMvc.perform(patch("/user/activate")
				.header("Authorization", bearer(token))
				.contentType(MediaType.APPLICATION_JSON)
				.content(credentials(email, PASSWORD)))
				.andExpect(status().isOk());

		createOrder(token, null).andExpect(status().isCreated());
	}

	@Test
	void cannotDeactivateAnotherUsersAccount() throws Exception {
		String victim = uniqueEmail();
		register(victim);
		String attackerToken = registerAndLogin();

		mockMvc.perform(patch("/user/deactivate")
				.header("Authorization", bearer(attackerToken))
				.contentType(MediaType.APPLICATION_JSON)
				.content(credentials(victim, PASSWORD)))
				.andExpect(status().isForbidden());
	}

}
