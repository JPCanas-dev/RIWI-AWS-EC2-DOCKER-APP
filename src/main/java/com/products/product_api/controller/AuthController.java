package com.products.product_api.controller;

import com.products.product_api.dto.auth.AuthResponse;
import com.products.product_api.dto.auth.LoginRequest;
import com.products.product_api.dto.auth.RegisterRequest;
import com.products.product_api.dto.auth.UserResponse;
import com.products.product_api.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador publico para registro de usuarios e inicio de sesion con JWT.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	// Registra un nuevo usuario y devuelve 201 Created con sus datos publicos
	@PostMapping("/register")
	public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
		UserResponse response = authService.register(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	// Autentica al usuario y retorna el token JWT Bearer
	@PostMapping("/login")
	public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
		return ResponseEntity.ok(authService.login(request));
	}
}
