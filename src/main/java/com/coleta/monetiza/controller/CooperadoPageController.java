package com.coleta.monetiza.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ResponseStatusException;

import com.coleta.monetiza.model.Cooperado;
import com.coleta.monetiza.model.PerfilUsuario;
import com.coleta.monetiza.model.Usuario;
import com.coleta.monetiza.security.SessaoUsuario;
import com.coleta.monetiza.service.ColaboradorService;
import com.coleta.monetiza.service.CooperadoService;
import com.coleta.monetiza.service.UsuarioService;

import jakarta.servlet.http.HttpSession;

@Controller
public class CooperadoPageController {

	@Autowired
	private UsuarioService usuarioService;

	@Autowired
	private CooperadoService cooperadoService;

	@Autowired
	private ColaboradorService colaboradorService;

	@GetMapping("/meuscolaboradores")
	public String meusColaboradores(HttpSession session, Model model) {
		Cooperado cooperado = cooperadoAtual(session);
		model.addAttribute("cooperado", cooperado);
		model.addAttribute("cooperativa", cooperado.getCooperativa());
		model.addAttribute("colaboradores",
				colaboradorService.listarPorCooperativa(cooperado.getCooperativa().getId()));
		return "meuscolaboradores";
	}

	private Cooperado cooperadoAtual(HttpSession session) {
		Usuario usuario = SessaoUsuario.email(session)
				.flatMap(usuarioService::buscarPorEmail)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Não autenticado"));
		if (usuario.getPerfil() != PerfilUsuario.COOPERADO) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN,
					"Esta área é exclusiva para cooperados");
		}
		return cooperadoService.buscarPorUsuarioEmail(usuario.getEmail())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
						"Cooperado não encontrado"));
	}
}
