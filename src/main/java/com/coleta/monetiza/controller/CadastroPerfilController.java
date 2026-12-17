package com.coleta.monetiza.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.coleta.monetiza.dto.ColaboradorCadastroRequest;
import com.coleta.monetiza.dto.CooperadoCadastroRequest;
import com.coleta.monetiza.dto.DestinadorCadastroRequest;
import com.coleta.monetiza.model.Cooperado;
import com.coleta.monetiza.model.Destinador;
import com.coleta.monetiza.security.SessaoUsuario;
import com.coleta.monetiza.service.ColaboradorService;
import com.coleta.monetiza.service.CooperadoService;
import com.coleta.monetiza.service.DestinadorService;
import com.coleta.monetiza.service.PessoaJuridicaService;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Controller
public class CadastroPerfilController {

	@Autowired
	private DestinadorService destinadorService;

	@Autowired
	private ColaboradorService colaboradorService;

	@Autowired
	private CooperadoService cooperadoService;

	@Autowired
	private PessoaJuridicaService pessoaJuridicaService;

	@GetMapping("/cadastrodestinador")
	public String cadastroDestinador(Model model) {
		model.addAttribute("form", new DestinadorCadastroRequest());
		return "cadastrodestinador";
	}

	@PostMapping("/cadastrodestinador")
	public String cadastrarDestinador(@ModelAttribute("form") DestinadorCadastroRequest form, Model model,
			HttpSession session, HttpServletResponse response) {
		try {
			Destinador destinador = destinadorService.registrar(form);
			SessaoUsuario.autenticar(session, destinador.getUsuario());
			return "redirect:/principal";
		} catch (ResponseStatusException ex) {
			return exibirErro(model, "cadastrodestinador", ex.getReason(), ex.getStatusCode().value(), response);
		} catch (DataIntegrityViolationException ex) {
			return exibirErro(model, "cadastrodestinador", "E-mail ou CPF já cadastrado",
					HttpStatus.CONFLICT.value(), response);
		}
	}

	@GetMapping("/cadastrocolaborador")
	public String cadastroColaborador(Model model) {
		model.addAttribute("form", new ColaboradorCadastroRequest());
		model.addAttribute("cooperativas", pessoaJuridicaService.findAll());
		return "cadastrocolaborador";
	}

	@PostMapping("/cadastrocolaborador")
	public String cadastrarColaborador(@ModelAttribute("form") ColaboradorCadastroRequest form, Model model,
			HttpSession session, HttpServletResponse response) {
		try {
			var colaborador = colaboradorService.registrar(form);
			SessaoUsuario.autenticar(session, colaborador.getUsuario());
			return "redirect:/principal";
		} catch (ResponseStatusException ex) {
			model.addAttribute("cooperativas", pessoaJuridicaService.findAll());
			return exibirErro(model, "cadastrocolaborador", ex.getReason(), ex.getStatusCode().value(), response);
		} catch (DataIntegrityViolationException ex) {
			model.addAttribute("cooperativas", pessoaJuridicaService.findAll());
			return exibirErro(model, "cadastrocolaborador", "E-mail ou CPF já cadastrado",
					HttpStatus.CONFLICT.value(), response);
		}
	}

	@GetMapping("/cadastrocooperado")
	public String cadastroCooperado(Model model) {
		model.addAttribute("form", new CooperadoCadastroRequest());
		return "cadastrocooperado";
	}

	@PostMapping("/cadastrocooperado")
	public String cadastrarCooperado(@ModelAttribute("form") CooperadoCadastroRequest form, Model model,
			HttpSession session, HttpServletResponse response) {
		try {
			Cooperado cooperado = cooperadoService.registrar(form);
			SessaoUsuario.autenticar(session, cooperado.getUsuario());
			return "redirect:/principal";
		} catch (ResponseStatusException ex) {
			return exibirErro(model, "cadastrocooperado", ex.getReason(), ex.getStatusCode().value(), response);
		} catch (DataIntegrityViolationException ex) {
			return exibirErro(model, "cadastrocooperado", "E-mail ou CNPJ já cadastrado",
					HttpStatus.CONFLICT.value(), response);
		}
	}

	private String exibirErro(Model model, String view, String mensagem, int status, HttpServletResponse response) {
		response.setStatus(status);
		model.addAttribute("erro", mensagem == null || mensagem.isBlank()
				? "Não foi possível concluir o cadastro"
				: mensagem);
		return view;
	}
}
