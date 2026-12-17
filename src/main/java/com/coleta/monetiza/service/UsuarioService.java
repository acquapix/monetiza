package com.coleta.monetiza.service;

import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.coleta.monetiza.model.PerfilUsuario;
import com.coleta.monetiza.model.Usuario;
import com.coleta.monetiza.repository.UsuarioRepository;

@Service
public class UsuarioService extends AbstractService<Usuario> {

	private final UsuarioRepository repository;
	private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

	public UsuarioService(UsuarioRepository repository) {
		super(repository);
		this.repository = repository;
	}

	@Override
	@Transactional
	public Usuario create(Usuario usuario) {
		return registrar(usuario.getNome(), usuario.getEmail(), usuario.getSenha());
	}

	@Transactional
	public Usuario registrar(String nome, String email, String senha) {
		return registrar(nome, email, senha, PerfilUsuario.ADMIN);
	}

	@Transactional
	public Usuario registrar(String nome, String email, String senha, PerfilUsuario perfil) {
		String emailNormalizado = email == null ? "" : email.trim().toLowerCase();

		if (repository.existsByEmailIgnoreCase(emailNormalizado)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado");
		}

		Usuario usuario = new Usuario();
		usuario.setNome(nome == null ? "" : nome.trim());
		usuario.setEmail(emailNormalizado);
		usuario.setSenha(passwordEncoder.encode(senha));
		usuario.setPerfil(perfil != null ? perfil : PerfilUsuario.ADMIN);
		return repository.save(usuario);
	}

	public Optional<Usuario> buscarPorEmail(String email) {
		if (email == null || email.isBlank()) {
			return Optional.empty();
		}
		return repository.findByEmailIgnoreCase(email.trim());
	}

	public Usuario autenticar(String email, String senha) {		String emailNormalizado = email == null ? "" : email.trim();
		Usuario usuario = repository.findByEmailIgnoreCase(emailNormalizado)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas"));

		if (senha == null || !passwordEncoder.matches(senha, usuario.getSenha())) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas");
		}

		return usuario;
	}
}
