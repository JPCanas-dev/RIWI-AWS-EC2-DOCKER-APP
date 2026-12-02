package com.products.product_api.security;

import com.products.product_api.entity.Usuario;
import com.products.product_api.repository.UsuarioRepository;
import java.util.Collections;
import java.util.Locale;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Carga los datos del usuario desde la base de datos usando el email como identificador.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

	private final UsuarioRepository usuarioRepository;

	public CustomUserDetailsService(UsuarioRepository usuarioRepository) {
		this.usuarioRepository = usuarioRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
		// Normaliza el email antes de consultar en PostgreSQL
		String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
		Usuario usuario = usuarioRepository.findByEmail(normalizedEmail)
				.orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

		return new User(
				usuario.getEmail(),
				usuario.getPassword(),
				Collections.emptyList()
		);
	}
}
