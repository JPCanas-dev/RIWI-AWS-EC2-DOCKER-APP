package com.products.product_api.dto.error;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
		Instant timestamp,
		int status,
		String error,
		String message,
		String path,
		Map<String, String> errors
) {
	public ErrorResponse(int status, String error, String message, String path) {
		this(Instant.now(), status, error, message, path, null);
	}

	public ErrorResponse(int status, String error, String message, String path, Map<String, String> errors) {
		this(Instant.now(), status, error, message, path, errors);
	}
}
