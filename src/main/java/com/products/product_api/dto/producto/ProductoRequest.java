package com.products.product_api.dto.producto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ProductoRequest(
		@NotBlank(message = "El nombre es obligatorio")
		@Size(max = 150, message = "El nombre no debe superar los 150 caracteres")
		String nombre,

		@Size(max = 500, message = "La descripcion no debe superar los 500 caracteres")
		String descripcion,

		@NotNull(message = "El precio es obligatorio")
		@Positive(message = "El precio debe ser mayor que cero")
		BigDecimal precio,

		@NotNull(message = "El stock es obligatorio")
		@PositiveOrZero(message = "El stock debe ser cero o mayor")
		Integer stock
) {
}
