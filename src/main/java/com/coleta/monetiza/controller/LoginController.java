package com.coleta.monetiza.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.coleta.monetiza.model.Usuario;
import com.coleta.monetiza.security.SessaoUsuario;
import com.coleta.monetiza.service.UsuarioService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping
public class LoginController {

	@Autowired
	private UsuarioService usuarioService;

	@PostMapping("/login")
	public String login(@RequestParam("email") String email, @RequestParam("senha") String senha,
			HttpServletRequest request, RedirectAttributes redirectAttributes) {
		try {
			Usuario usuario = usuarioService.autenticar(email, senha);
			HttpSession session = request.getSession(true);
			SessaoUsuario.autenticar(session, usuario);
			return "redirect:/principal";
		} catch (ResponseStatusException ex) {
			redirectAttributes.addFlashAttribute("erroLogin", "E-mail ou senha inválidos");
			return "redirect:/";
		}
	}

	@PostMapping("/logout")
	public String logout(HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		if (session != null) {
			session.invalidate();
		}
		return "redirect:/";
	}
}
