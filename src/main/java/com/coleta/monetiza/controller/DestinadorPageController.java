package com.coleta.monetiza.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.coleta.monetiza.dto.AgendamentoColetaRequest;
import com.coleta.monetiza.model.Destinador;
import com.coleta.monetiza.model.LocalColeta;
import com.coleta.monetiza.model.PerfilUsuario;
import com.coleta.monetiza.model.TipoColeta;
import com.coleta.monetiza.model.TrocaPontos;
import com.coleta.monetiza.model.Usuario;
import com.coleta.monetiza.security.SessaoUsuario;
import com.coleta.monetiza.service.AgendamentoColetaService;
import com.coleta.monetiza.service.BeneficioService;
import com.coleta.monetiza.service.DestinadorService;
import com.coleta.monetiza.service.PessoaJuridicaService;
import com.coleta.monetiza.service.SubtipoResiduoService;
import com.coleta.monetiza.service.UsuarioService;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Controller
public class DestinadorPageController {

	@Autowired
	private UsuarioService usuarioService;

	@Autowired
	private DestinadorService destinadorService;

	@Autowired
	private SubtipoResiduoService subtipoResiduoService;

	@Autowired
	private AgendamentoColetaService agendamentoColetaService;

	@Autowired
	private BeneficioService beneficioService;

	@Autowired
	private PessoaJuridicaService pessoaJuridicaService;

	@GetMapping("/agendamentocoleta")
	public String agendamentoColeta(HttpSession session, Model model) {
		Destinador destinador = destinadorAtual(session);
		carregarModeloAgendamento(model, destinador);
		model.addAttribute("form", new AgendamentoColetaRequest());
		return "agendamentocoleta";
	}

	@PostMapping("/agendamentocoleta")
	public String agendarColeta(@ModelAttribute("form") AgendamentoColetaRequest form, HttpSession session,
			Model model, HttpServletResponse response, RedirectAttributes redirectAttributes) {
		Destinador destinador = destinadorAtual(session);
		try {
			agendamentoColetaService.agendar(destinador, form);
			redirectAttributes.addFlashAttribute("mensagem", "Coleta agendada com sucesso!");
			return "redirect:/agendamentocoleta";
		} catch (ResponseStatusException ex) {
			response.setStatus(ex.getStatusCode().value());
			model.addAttribute("erro", ex.getReason());
			carregarModeloAgendamento(model, destinador);
			model.addAttribute("form", form);
			return "agendamentocoleta";
		}
	}

	@GetMapping("/meusagendamentos")
	public String meusAgendamentos() {
		return "redirect:/agendamentocoleta";
	}

	@GetMapping("/pontuacao")
	public String pontuacao(HttpSession session, Model model) {
		Destinador destinador = destinadorAtual(session);
		model.addAttribute("destinador", destinador);
		model.addAttribute("trocas", destinadorService.listarTrocas(destinador.getId()));
		model.addAttribute("resgates", beneficioService.listarResgates(destinador.getId()));
		model.addAttribute("pontosPorToken", DestinadorService.PONTOS_POR_TOKEN);
		model.addAttribute("kgPorPonto", DestinadorService.KG_POR_PONTO);
		return "pontuacao";
	}

	@PostMapping("/pontuacao/trocar")
	public String trocarPontos(HttpSession session, RedirectAttributes redirectAttributes) {
		Destinador destinador = destinadorAtual(session);
		try {
			TrocaPontos troca = destinadorService.converterPontosEmTokens(destinador);
			redirectAttributes.addFlashAttribute("mensagem",
					"Troca realizada: " + troca.getTokensGerados() + " token(s) gerado(s).");
		} catch (ResponseStatusException ex) {
			redirectAttributes.addFlashAttribute("erro", ex.getReason());
		}
		return "redirect:/pontuacao";
	}

	@GetMapping("/beneficios")
	public String beneficios(HttpSession session, Model model) {
		Destinador destinador = destinadorAtual(session);
		model.addAttribute("destinador", destinador);
		model.addAttribute("beneficios", beneficioService.listarAtivos());
		model.addAttribute("resgates", beneficioService.listarResgates(destinador.getId()));
		return "beneficios";
	}

	@PostMapping("/beneficios/resgatar")
	public String resgatarBeneficio(@RequestParam("beneficioId") Long beneficioId, HttpSession session,
			RedirectAttributes redirectAttributes) {
		Destinador destinador = destinadorAtual(session);
		try {
			var resgate = beneficioService.resgatar(destinador, beneficioId);
			redirectAttributes.addFlashAttribute("mensagem",
					"Benefício resgatado: " + resgate.getBeneficio().getNome() + ".");
		} catch (ResponseStatusException ex) {
			redirectAttributes.addFlashAttribute("erro", ex.getReason());
		}
		return "redirect:/beneficios";
	}

	@GetMapping("/subtipos")
	public String subtipos(HttpSession session, Model model) {
		Destinador destinador = destinadorAtual(session);
		model.addAttribute("destinador", destinador);
		model.addAttribute("subtipos", subtipoResiduoService.listarDisponiveis(destinador));
		model.addAttribute("tipos", TipoColeta.values());
		return "subtipos";
	}

	@PostMapping("/subtipos")
	public String criarSubtipo(@RequestParam("nome") String nome, @RequestParam("categoria") TipoColeta categoria,
			HttpSession session, RedirectAttributes redirectAttributes) {
		Destinador destinador = destinadorAtual(session);
		try {
			subtipoResiduoService.criar(nome, categoria, destinador);
			redirectAttributes.addFlashAttribute("mensagem", "Subtipo personalizado criado com sucesso!");
		} catch (ResponseStatusException ex) {
			redirectAttributes.addFlashAttribute("erro", ex.getReason());
		}
		return "redirect:/subtipos";
	}

	private void carregarModeloAgendamento(Model model, Destinador destinador) {
		model.addAttribute("destinador", destinador);
		model.addAttribute("subtipos", subtipoResiduoService.listarDisponiveis(destinador));
		model.addAttribute("cooperativas", pessoaJuridicaService.findAll());
		model.addAttribute("tipos", TipoColeta.values());
		model.addAttribute("locais", LocalColeta.values());
		model.addAttribute("agendamentos", agendamentoColetaService.listarPorDestinador(destinador.getId()));
	}

	private Destinador destinadorAtual(HttpSession session) {
		Usuario usuario = SessaoUsuario.email(session)
				.flatMap(usuarioService::buscarPorEmail)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Não autenticado"));
		if (usuario.getPerfil() != PerfilUsuario.DESTINADOR) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN,
					"Esta área é exclusiva para destinadores de resíduos");
		}
		return destinadorService.buscarPorUsuarioEmail(usuario.getEmail())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
						"Destinador não encontrado"));
	}
}
