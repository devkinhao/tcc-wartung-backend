package com.engenhariamaas.wartung;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@SpringBootTest
@AutoConfigureMockMvc
class WartungApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void contextLoads() {
	}

	/** A documentação da API só aparece com SWAGGER_ENABLED, pois as rotas dela não exigem autenticação. */
	@Test
	void apiDocsAreNotExposedByDefault() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(content().string(not(containsString("openapi"))));
	}

}
