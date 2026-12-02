package com.products.product_api.service;

import com.products.product_api.dto.producto.ProductoRequest;
import com.products.product_api.dto.producto.ProductoResponse;
import com.products.product_api.entity.Producto;
import com.products.product_api.exception.ResourceNotFoundException;
import com.products.product_api.repository.ProductoRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio con las operaciones CRUD transaccionales sobre la entidad Producto.
 */
@Service
public class ProductoService {

	private final ProductoRepository productoRepository;

	public ProductoService(ProductoRepository productoRepository) {
		this.productoRepository = productoRepository;
	}

	// Lista todos los productos en orden ascendente por id
	@Transactional(readOnly = true)
	public List<ProductoResponse> findAll() {
		return productoRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
				.stream()
				.map(this::toResponse)
				.toList();
	}

	// Busca un producto por id o lanza 404 si no existe
	@Transactional(readOnly = true)
	public ProductoResponse findById(Long id) {
		Producto producto = productoRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + id));
		return toResponse(producto);
	}

	// Persiste un nuevo producto normalizando espacios en nombre y descripcion
	@Transactional
	public ProductoResponse create(ProductoRequest request) {
		Producto producto = new Producto(
				request.nombre().trim(),
				request.descripcion() != null ? request.descripcion().trim() : null,
				request.precio(),
				request.stock()
		);
		Producto saved = productoRepository.save(producto);
		return toResponse(saved);
	}

	// Actualiza los datos de un producto existente o lanza 404 si no existe
	@Transactional
	public ProductoResponse update(Long id, ProductoRequest request) {
		Producto producto = productoRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + id));

		producto.setNombre(request.nombre().trim());
		producto.setDescripcion(request.descripcion() != null ? request.descripcion().trim() : null);
		producto.setPrecio(request.precio());
		producto.setStock(request.stock());

		Producto updated = productoRepository.save(producto);
		return toResponse(updated);
	}

	// Verifica existencia antes de eliminar para responder 404 cuando no existe
	@Transactional
	public void delete(Long id) {
		if (!productoRepository.existsById(id)) {
			throw new ResourceNotFoundException("Producto no encontrado con id: " + id);
		}
		productoRepository.deleteById(id);
	}

	private ProductoResponse toResponse(Producto producto) {
		return new ProductoResponse(
				producto.getId(),
				producto.getNombre(),
				producto.getDescripcion(),
				producto.getPrecio(),
				producto.getStock()
		);
	}
}
