package com.products.product_api.controller;

import com.products.product_api.dto.producto.ProductoRequest;
import com.products.product_api.dto.producto.ProductoResponse;
import com.products.product_api.service.ProductoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST protegido con JWT para la gestion CRUD de productos.
 */
@RestController
@RequestMapping("/api/productos")
public class ProductoController {

	private final ProductoService productoService;

	public ProductoController(ProductoService productoService) {
		this.productoService = productoService;
	}

	// Lista todos los productos ordenados por id
	@GetMapping
	public ResponseEntity<List<ProductoResponse>> findAll() {
		return ResponseEntity.ok(productoService.findAll());
	}

	// Obtiene un producto especifico por su identificador
	@GetMapping("/{id}")
	public ResponseEntity<ProductoResponse> findById(@PathVariable Long id) {
		return ResponseEntity.ok(productoService.findById(id));
	}

	// Crea un nuevo producto validando los campos de entrada
	@PostMapping
	public ResponseEntity<ProductoResponse> create(@Valid @RequestBody ProductoRequest request) {
		ProductoResponse created = productoService.create(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(created);
	}

	// Actualiza un producto existente por su id
	@PutMapping("/{id}")
	public ResponseEntity<ProductoResponse> update(
			@PathVariable Long id,
			@Valid @RequestBody ProductoRequest request
	) {
		return ResponseEntity.ok(productoService.update(id, request));
	}

	// Elimina un producto por su id y responde 204 No Content
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		productoService.delete(id);
		return ResponseEntity.noContent().build();
	}
}
