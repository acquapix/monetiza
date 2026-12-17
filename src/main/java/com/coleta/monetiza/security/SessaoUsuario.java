package com.coleta.monetiza.security;

import java.util.Optional;

import com.coleta.monetiza.model.PerfilUsuario;
import com.coleta.monetiza.model.Usuario;

import jakarta.servlet.http.HttpSession;

public final class SessaoUsuario {

	public static final String ATTR_EMAIL = "usuarioEmail";
	public static final String ATTR_NOME = "usuarioNome";
	public static final String ATTR_PERFIL = "usuarioPerfil";

	private SessaoUsuario() {
	}

	public static Optional<String> email(HttpSession session) {
		if (session == null) {
			return Optional.empty();
		}
		Object email = session.getAttribute(ATTR_EMAIL);
		return email == null ? Optional.empty() : Optional.of(email.toString());
	}

	public static Optional<PerfilUsuario> perfil(HttpSession session) {
		if (session == null) {
			return Optional.empty();
		}
		Object perfil = session.getAttribute(ATTR_PERFIL);
		if (perfil == null) {
			return Optional.empty();
		}
		try {
			return Optional.of(PerfilUsuario.valueOf(perfil.toString()));
		} catch (IllegalArgumentException ex) {
			return Optional.empty();
		}
	}

	public static void autenticar(HttpSession session, Usuario usuario) {
		if (session == null || usuario == null) {
			return;
		}
		session.setAttribute(ATTR_EMAIL, usuario.getEmail());
		session.setAttribute(ATTR_NOME, usuario.getNome());
		session.setAttribute(ATTR_PERFIL,
				usuario.getPerfil() != null ? usuario.getPerfil().name() : PerfilUsuario.ADMIN.name());
	}
}
