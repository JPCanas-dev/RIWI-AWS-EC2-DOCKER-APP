package com.products.product_api.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
		@NotBlank(message = "El nombre es obligatorio")
		@Size(max = 120, message = "El nombre no debe superar los 120 caracteres")
		String nombre,

		@NotBlank(message = "El email es obligatorio")
		@Email(message = "El email debe tener un formato valido")
		@Size(max = 150, message = "El email no debe superar los 150 caracteres")
		String email,

		@NotBlank(message = "La contrasena es obligatoria")
		@Size(min = 6, max = 100, message = "La contrasena debe tener entre 6 y 100 caracteres")
		String password
) {
}
