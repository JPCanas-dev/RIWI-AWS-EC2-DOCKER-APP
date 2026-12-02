package com.products.product_api.controller;

import java.time.Instant;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador publico para verificar el estado de salud de la aplicacion.
 */
@RestController
@RequestMapping("/api/health")
public class HealthController {

	// Endpoint usado por Docker/AWS/Postman para comprobar que la API responde
	@GetMapping
	public ResponseEntity<Map<String, Object>> health() {
		return ResponseEntity.ok(Map.of(
				"status", "UP",
				"service", "product-api",
				"timestamp", Instant.now().toString()
		));
	}
}
