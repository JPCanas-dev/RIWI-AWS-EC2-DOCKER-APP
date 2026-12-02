package com.products.product_api.dto.auth;

public record AuthResponse(
		String token,
		String type
) {
	public AuthResponse(String token) {
		this(token, "Bearer");
	}
}
