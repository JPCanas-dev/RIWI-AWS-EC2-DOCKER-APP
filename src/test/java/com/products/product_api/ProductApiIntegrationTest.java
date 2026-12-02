package com.products.product_api;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Pruebas de integracion para verificar health, seguridad JWT y CRUD completo de productos.
 */
@SpringBootTest
class ProductApiIntegrationTest {

	@Autowired
	private WebApplicationContext context;

	@Autowired
	private ObjectMapper objectMapper;

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		// Configura MockMvc con la cadena completa de filtros de Spring Security
		this.mockMvc = MockMvcBuilders.webAppContextSetup(context)
				.apply(springSecurity())
				.build();
	}

	@Test
	void healthEndpointShouldBePublic() throws Exception {
		mockMvc.perform(get("/api/health"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("UP"));
	}

	@Test
	void productosWithoutTokenShouldReturn401Json() throws Exception {
		mockMvc.perform(get("/api/productos"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.status").value(401))
				.andExpect(jsonPath("$.message").value("No autorizado: se requiere un token JWT valido"));
	}

	@Test
	void fullAuthAndProductosCrudFlow() throws Exception {
		// 1. Registro de usuario
		String registerJson = """
				{
					"nombre": "Usuario Test",
					"email": "test.flow@example.com",
					"password": "Password123!"
				}
				""";

		mockMvc.perform(post("/api/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content(registerJson))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.email").value("test.flow@example.com"));

		// 2. Login y extraccion del token JWT
		String loginJson = """
				{
					"email": "test.flow@example.com",
					"password": "Password123!"
				}
				""";

		MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(loginJson))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.token").isNotEmpty())
				.andReturn();

		JsonNode loginNode = objectMapper.readTree(loginResult.getResponse().getContentAsString());
		String token = loginNode.get("token").asString();

		// 3. Crear producto
		String createProductJson = """
				{
					"nombre": "Laptop Pro",
					"descripcion": "Laptop 16GB RAM",
					"precio": 1250.50,
					"stock": 10
				}
				""";

		MvcResult createResult = mockMvc.perform(post("/api/productos")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(createProductJson))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.nombre").value("Laptop Pro"))
				.andReturn();

		JsonNode createdNode = objectMapper.readTree(createResult.getResponse().getContentAsString());
		long productId = createdNode.get("id").asLong();

		// 4. Listar y obtener por id
		mockMvc.perform(get("/api/productos")
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].id").value(productId));

		mockMvc.perform(get("/api/productos/{id}", productId)
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nombre").value("Laptop Pro"));

		// 5. Actualizar producto
		String updateProductJson = """
				{
					"nombre": "Laptop Pro M3",
					"descripcion": "Laptop 32GB RAM",
					"precio": 1500.00,
					"stock": 5
				}
				""";

		mockMvc.perform(put("/api/productos/{id}", productId)
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(updateProductJson))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nombre").value("Laptop Pro M3"))
				.andExpect(jsonPath("$.stock").value(5));

		// 6. Eliminar producto y verificar 404 posterior
		mockMvc.perform(delete("/api/productos/{id}", productId)
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isNoContent());

		mockMvc.perform(get("/api/productos/{id}", productId)
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isNotFound());
	}
}
