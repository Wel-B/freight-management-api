package com.backend.freight.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;

import com.backend.freight.support.IntegrationTestSupport;
import com.jayway.jsonpath.JsonPath;

class OrderControllerIntegrationTest extends IntegrationTestSupport {

	@Test
	void createsOrderWithoutInvoiceAndCalculatesFees() throws Exception {
		String token = registerAndLogin();

		createOrder(token, null)
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.status").value("WAITING_PRODUCT"))
				.andExpect(jsonPath("$.agtFee").value(16.0))
				.andExpect(jsonPath("$.amountToPay").value(71.0))
				.andExpect(jsonPath("$.hasInvoice").value(false));
	}

	@Test
	void requiresAuthenticationToCreateOrder() throws Exception {
		createOrder(null, null).andExpect(status().isUnauthorized());
	}

	@Test
	void rejectsInvalidPayload() throws Exception {
		String token = registerAndLogin();

		String json = ORDER_JSON.replace("\"quantity\": 2", "\"quantity\": 0")
				.replace("https://example.com/produto", "javascript:alert(1)");

		createOrder(token, json, null)
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("VALIDATION_ERROR"))
				.andExpect(jsonPath("$.fields.length()").value(2));
	}

	@Test
	void rejectsFileThatIsNotAPdf() throws Exception {
		String token = registerAndLogin();

		MockMultipartFile fake = new MockMultipartFile("invoice", "fatura.pdf", MediaType.APPLICATION_PDF_VALUE,
				"isto não é um pdf".getBytes(StandardCharsets.UTF_8));

		createOrder(token, fake).andExpect(status().isBadRequest());
	}

	@Test
	void servesInvoiceOnlyToOwnerAndAdmin() throws Exception {
		String owner = registerAndLogin();
		String other = registerAndLogin();

		String body = createOrder(owner, pdf())
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.hasInvoice").value(true))
				.andReturn()
				.getResponse()
				.getContentAsString();

		long id = ((Number) JsonPath.read(body, "$.id")).longValue();

		mockMvc.perform(get("/order/" + id + "/invoice").header("Authorization", bearer(owner)))
				.andExpect(status().isOk())
				.andExpect(content().contentType(MediaType.APPLICATION_PDF));

		mockMvc.perform(get("/order/" + id + "/invoice").header("Authorization", bearer(adminToken())))
				.andExpect(status().isOk());

		mockMvc.perform(get("/order/" + id + "/invoice").header("Authorization", bearer(other)))
				.andExpect(status().isNotFound());
	}

	@Test
	void usersOnlySeeTheirOwnOrdersButAdminSeesAll() throws Exception {
		String ownerToken = registerAndLogin();
		String otherToken = registerAndLogin();
		long id = createOrderAndGetId(ownerToken);

		String filter = "$[?(@.id == " + id + ")]";

		mockMvc.perform(get("/order/status").param("status", "WAITING_PRODUCT")
				.header("Authorization", bearer(ownerToken)))
				.andExpect(status().isOk())
				.andExpect(jsonPath(filter).isNotEmpty());

		mockMvc.perform(get("/order/status").param("status", "WAITING_PRODUCT")
				.header("Authorization", bearer(otherToken)))
				.andExpect(status().isOk())
				.andExpect(jsonPath(filter).isEmpty());

		mockMvc.perform(get("/order/status").param("status", "WAITING_PRODUCT")
				.header("Authorization", bearer(adminToken())))
				.andExpect(status().isOk())
				.andExpect(jsonPath(filter).isNotEmpty());
	}

	@Test
	void otherUsersCannotReadAnOrder() throws Exception {
		String ownerToken = registerAndLogin();
		String otherToken = registerAndLogin();
		long id = createOrderAndGetId(ownerToken);

		mockMvc.perform(get("/order/" + id).header("Authorization", bearer(ownerToken)))
				.andExpect(status().isOk());

		mockMvc.perform(get("/order/" + id).header("Authorization", bearer(otherToken)))
				.andExpect(status().isNotFound());
	}

	@Test
	void invalidStatusParameterIsABadRequest() throws Exception {
		String token = registerAndLogin();

		mockMvc.perform(get("/order/status").param("status", "INEXISTENTE")
				.header("Authorization", bearer(token)))
				.andExpect(status().isBadRequest());
	}

	@Test
	void onlyAdminCanAdvanceAnOrder() throws Exception {
		String ownerToken = registerAndLogin();
		long id = createOrderAndGetId(ownerToken);

		mockMvc.perform(patch("/order/" + id + "/advance").header("Authorization", bearer(ownerToken)))
				.andExpect(status().isForbidden());

		mockMvc.perform(patch("/order/" + id + "/advance").header("Authorization", bearer(adminToken())))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("RECEIVED"))
				.andExpect(jsonPath("$.receivedAt").isNotEmpty());

		mockMvc.perform(get("/order/" + id).header("Authorization", bearer(ownerToken)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("RECEIVED"));
	}

	@Test
	void orderCannotAdvanceAfterDelivery() throws Exception {
		String ownerToken = registerAndLogin();
		String admin = adminToken();
		long id = createOrderAndGetId(ownerToken);

		for (int i = 0; i < 5; i++) {
			mockMvc.perform(patch("/order/" + id + "/advance").header("Authorization", bearer(admin)))
					.andExpect(status().isOk());
		}

		mockMvc.perform(patch("/order/" + id + "/advance").header("Authorization", bearer(admin)))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.error").value("INVALID_STATE"));
	}

}
