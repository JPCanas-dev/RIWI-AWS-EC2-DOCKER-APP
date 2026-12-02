package com.products.product_api.dto.auth;

public record UserResponse(
		Long id,
		String nombre,
		String email
) {
}
