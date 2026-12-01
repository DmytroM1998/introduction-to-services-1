package com.mf.auth_server;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.lessThanOrEqualTo;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
		"eureka.client.enabled=false",
		"spring.security.oauth2.authorizationserver.issuer=https://issuer.example"
})
@AutoConfigureMockMvc
class AuthServerApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void contextLoads() {
	}

	@Test
	void tokenEndpoint_acceptsConfiguredResourceServiceClientCredentials() throws Exception {
		MvcResult result = mockMvc.perform(post("/oauth2/token")
						.with(httpBasic("resource-service-client", "secret"))
						.param("grant_type", "client_credentials")
						.param("scope", "ROLE_USER"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.access_token").isNotEmpty())
				.andExpect(jsonPath("$.token_type").value("Bearer"))
				.andExpect(jsonPath("$.expires_in").value(allOf(greaterThan(0), lessThanOrEqualTo(20))))
				.andReturn();

		String token = result.getResponse().getContentAsString();
		String accessToken = new ObjectMapper()
				.readTree(token)
				.get("access_token")
				.asText();

		assertThat(SignedJWT.parse(accessToken)
				.getJWTClaimsSet()
				.getIssuer())
				.isEqualTo("https://issuer.example");
	}

}
