package com.backend.freight.support;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;

import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public abstract class IntegrationTestSupport {

	protected static final String PASSWORD = "Senha-Forte-123";
	protected static final String ADMIN_EMAIL = "admin@test.local";
	protected static final String ADMIN_PASSWORD = "Admin-Test-12345";

	protected static final String ORDER_JSON = """
			{
			  "category": "Eletrónicos",
			  "product": "Auriculares Bluetooth",
			  "quantity": 2,
			  "link": "https://example.com/produto",
			  "trackingNumber": "TBA123456789",
			  "declaredAmount": 100.00,
			  "declaredWeight": 1.5
			}
			""";

	@Autowired
	protected MockMvc mockMvc;

	protected String uniqueEmail() {
		return "user-" + UUID.randomUUID() + "@test.local";
	}

	protected static String bearer(String token) {
		return "Bearer " + token;
	}

	protected static MockMultipartFile pdf() {
		return new MockMultipartFile("invoice", "fatura.pdf", MediaType.APPLICATION_PDF_VALUE,
				"%PDF-1.4\n% ficheiro de teste\n".getBytes(StandardCharsets.US_ASCII));
	}

	protected void register(String email) throws Exception {
		String json = """
				{"fullName":"Maria Silva","phoneNumber":"923456789","email":"%s","password":"%s"}
				""".formatted(email, PASSWORD);

		mockMvc.perform(post("/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content(json))
				.andExpect(status().isCreated());
	}

	protected String login(String email, String password) throws Exception {
		String json = """
				{"email":"%s","password":"%s"}
				""".formatted(email, password);

		String response = mockMvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(json))
				.andExpect(status().isOk())
				.andReturn()
				.getResponse()
				.getContentAsString();

		return JsonPath.read(response, "$.token");
	}

	protected String registerAndLogin() throws Exception {
		String email = uniqueEmail();
		register(email);
		return login(email, PASSWORD);
	}

	protected String adminToken() throws Exception {
		return login(ADMIN_EMAIL, ADMIN_PASSWORD);
	}

	protected ResultActions createOrder(String token, MockMultipartFile invoice) throws Exception {
		return createOrder(token, ORDER_JSON, invoice);
	}

	protected ResultActions createOrder(String token, String orderJson, MockMultipartFile invoice) throws Exception {
		MockMultipartHttpServletRequestBuilder request = multipart("/order");
		request.file(new MockMultipartFile("order", "order.json", MediaType.APPLICATION_JSON_VALUE,
				orderJson.getBytes(StandardCharsets.UTF_8)));
		if (invoice != null) {
			request.file(invoice);
		}
		if (token != null) {
			request.header("Authorization", bearer(token));
		}
		return mockMvc.perform(request);
	}

	protected long createOrderAndGetId(String token) throws Exception {
		String body = createOrder(token, null)
				.andExpect(status().isCreated())
				.andReturn()
				.getResponse()
				.getContentAsString();

		return ((Number) JsonPath.read(body, "$.id")).longValue();
	}

}
