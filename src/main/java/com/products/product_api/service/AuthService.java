package com.products.product_api.service;

import com.products.product_api.dto.auth.AuthResponse;
import com.products.product_api.dto.auth.LoginRequest;
import com.products.product_api.dto.auth.RegisterRequest;
import com.products.product_api.dto.auth.UserResponse;
import com.products.product_api.entity.Usuario;
import com.products.product_api.exception.EmailAlreadyExistsException;
import com.products.product_api.repository.UsuarioRepository;
import com.products.product_api.security.JwtService;
import java.util.Locale;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Logica de negocio para registro de cuentas y generacion de tokens JWT en login.
 */
@Service
public class AuthService {

	private final UsuarioRepository usuarioRepository;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;

	public AuthService(
			UsuarioRepository usuarioRepository,
			PasswordEncoder passwordEncoder,
			AuthenticationManager authenticationManager,
			JwtService jwtService
	) {
		this.usuarioRepository = usuarioRepository;
		this.passwordEncoder = passwordEncoder;
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
	}

	// Crea el usuario verificando email unico y cifrando la contrasena con BCrypt
	@Transactional
	public UserResponse register(RegisterRequest request) {
		String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
		if (usuarioRepository.existsByEmail(normalizedEmail)) {
			throw new EmailAlreadyExistsException("El email ya se encuentra registrado");
		}

		Usuario usuario = new Usuario(
				request.nombre().trim(),
				normalizedEmail,
				passwordEncoder.encode(request.password())
		);
		Usuario saved = usuarioRepository.save(usuario);
		return new UserResponse(saved.getId(), saved.getNombre(), saved.getEmail());
	}

	// Valida credenciales con AuthenticationManager y emite un token JWT
	public AuthResponse login(LoginRequest request) {
		String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
		Authentication authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(normalizedEmail, request.password())
		);

		UserDetails userDetails = (UserDetails) authentication.getPrincipal();
		String token = jwtService.generateToken(userDetails);
		return new AuthResponse(token);
	}
}
