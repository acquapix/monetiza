package com.coleta.monetiza.service;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.coleta.monetiza.dto.ColaboradorCadastroRequest;
import com.coleta.monetiza.model.Colaborador;
import com.coleta.monetiza.model.PerfilUsuario;
import com.coleta.monetiza.model.PessoaJuridica;
import com.coleta.monetiza.model.Usuario;
import com.coleta.monetiza.repository.ColaboradorRepository;

@Service
public class ColaboradorService extends AbstractService<Colaborador> {

	private final ColaboradorRepository repository;
	private final UsuarioService usuarioService;
	private final PessoaJuridicaService pessoaJuridicaService;
	private final ValidacaoService validacaoService;

	public ColaboradorService(ColaboradorRepository repository, UsuarioService usuarioService,
			PessoaJuridicaService pessoaJuridicaService, ValidacaoService validacaoService) {
		super(repository);
		this.repository = repository;
		this.usuarioService = usuarioService;
		this.pessoaJuridicaService = pessoaJuridicaService;
		this.validacaoService = validacaoService;
	}

	@Transactional
	public Colaborador registrar(ColaboradorCadastroRequest request) {
		validarSenhas(request.getSenha(), request.getConfirmacaoSenha());
		validacaoService.validar(request);

		String cpf = DocumentoValidator.normalizarCpf(request.getCpf());
		if (cpf == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CPF inválido");
		}
		if (repository.existsByCpf(cpf)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "CPF já cadastrado");
		}

		PessoaJuridica cooperativa = pessoaJuridicaService.findById(request.getCooperativaId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
						"Cooperativa não encontrada"));

		Usuario usuario = usuarioService.registrar(request.getNome(), request.getEmail(), request.getSenha(),
				PerfilUsuario.COLABORADOR);

		Colaborador colaborador = new Colaborador();
		colaborador.setUsuario(usuario);
		colaborador.setCpf(cpf);
		colaborador.setCooperativa(cooperativa);
		return repository.save(colaborador);
	}

	public Optional<Colaborador> buscarPorUsuarioEmail(String email) {
		if (email == null || email.isBlank()) {
			return Optional.empty();
		}
		return repository.findByUsuario_EmailIgnoreCase(email.trim());
	}

	public List<Colaborador> listarPorCooperativa(Long cooperativaId) {
		return repository.findByCooperativaIdOrderByUsuarioNomeAsc(cooperativaId);
	}

	private void validarSenhas(String senha, String confirmacaoSenha) {
		if (senha == null || !senha.equals(confirmacaoSenha)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "As senhas não conferem");
		}
	}
}
