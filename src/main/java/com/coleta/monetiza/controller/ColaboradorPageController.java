package com.coleta.monetiza.controller;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.coleta.monetiza.model.Colaborador;
import com.coleta.monetiza.model.PerfilUsuario;
import com.coleta.monetiza.model.Usuario;
import com.coleta.monetiza.security.SessaoUsuario;
import com.coleta.monetiza.service.AgendamentoColetaService;
import com.coleta.monetiza.service.ColaboradorService;
import com.coleta.monetiza.service.UsuarioService;

import jakarta.servlet.http.HttpSession;

@Controller
public class ColaboradorPageController {

	@Autowired
	private UsuarioService usuarioService;

	@Autowired
	private ColaboradorService colaboradorService;

	@Autowired
	private AgendamentoColetaService agendamentoColetaService;

	@GetMapping("/coletasdisponiveis")
	public String coletasDisponiveis(HttpSession session, Model model) {
		Colaborador colaborador = colaboradorAtual(session);
		model.addAttribute("colaborador", colaborador);
		model.addAttribute("cooperativa", colaborador.getCooperativa());
		model.addAttribute("agendamentos",
				agendamentoColetaService.listarPendentesPorCooperativa(colaborador.getCooperativa().getId()));
		model.addAttribute("concluidas",
				agendamentoColetaService.listarConcluidasPorColaborador(colaborador.getId()));
		return "coletasdisponiveis";
	}

	@PostMapping("/coletas/concluir")
	public String concluirColeta(@RequestParam("agendamentoId") Long agendamentoId,
			@RequestParam("pesoKg") String pesoKg, HttpSession session, RedirectAttributes redirectAttributes) {
		Colaborador colaborador = colaboradorAtual(session);
		try {
			BigDecimal peso = new BigDecimal(pesoKg.trim().replace(",", "."));
			var agendamento = agendamentoColetaService.concluir(agendamentoId, peso, colaborador);
			redirectAttributes.addFlashAttribute("mensagem",
					"Coleta concluída: " + agendamento.getPesoKg() + " kg registrados.");
		} catch (NumberFormatException ex) {
			redirectAttributes.addFlashAttribute("erro", "Peso inválido");
		} catch (ResponseStatusException ex) {
			redirectAttributes.addFlashAttribute("erro", ex.getReason());
		}
		return "redirect:/coletasdisponiveis";
	}

	private Colaborador colaboradorAtual(HttpSession session) {
		Usuario usuario = SessaoUsuario.email(session)
				.flatMap(usuarioService::buscarPorEmail)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Não autenticado"));
		if (usuario.getPerfil() != PerfilUsuario.COLABORADOR) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN,
					"Esta área é exclusiva para colaboradores de cooperativa");
		}
		return colaboradorService.buscarPorUsuarioEmail(usuario.getEmail())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
						"Colaborador não encontrado"));
	}
}
