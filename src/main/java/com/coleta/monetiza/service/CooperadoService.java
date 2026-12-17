package com.coleta.monetiza.service;

import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.coleta.monetiza.dto.CooperadoCadastroRequest;
import com.coleta.monetiza.model.Cooperado;
import com.coleta.monetiza.model.PerfilUsuario;
import com.coleta.monetiza.model.PessoaJuridica;
import com.coleta.monetiza.model.Usuario;
import com.coleta.monetiza.repository.CooperadoRepository;

@Service
public class CooperadoService extends AbstractService<Cooperado> {

	private final CooperadoRepository repository;
	private final UsuarioService usuarioService;
	private final PessoaJuridicaService pessoaJuridicaService;
	private final ValidacaoService validacaoService;

	public CooperadoService(CooperadoRepository repository, UsuarioService usuarioService,
			PessoaJuridicaService pessoaJuridicaService, ValidacaoService validacaoService) {
		super(repository);
		this.repository = repository;
		this.usuarioService = usuarioService;
		this.pessoaJuridicaService = pessoaJuridicaService;
		this.validacaoService = validacaoService;
	}

	@Transactional
	public Cooperado registrar(CooperadoCadastroRequest request) {
		validarSenhas(request.getSenha(), request.getConfirmacaoSenha());
		validacaoService.validar(request);

		String cnpj = DocumentoValidator.normalizarCnpj(request.getCnpj());
		if (cnpj == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CNPJ inválido");
		}
		if (pessoaJuridicaService.existePorCnpj(cnpj)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "CNPJ já cadastrado");
		}

		String endereco;
		try {
			endereco = EnderecoUtil.formatar(request.getRua(), request.getNumero(), request.getBairro(),
					request.getCidade(), request.getEstado(), request.getCep());
		} catch (IllegalArgumentException ex) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
		}

		Usuario usuario = usuarioService.registrar(request.getNomeCooperativa(), request.getEmail(),
				request.getSenha(), PerfilUsuario.COOPERADO);

		PessoaJuridica cooperativa = new PessoaJuridica();
		cooperativa.setNome(request.getNomeCooperativa().trim());
		cooperativa.setEndereco(endereco);
		cooperativa.setCnpj(cnpj);
		cooperativa.setRamoAtividade("Cooperativa");
		cooperativa = pessoaJuridicaService.create(cooperativa);

		Cooperado cooperado = new Cooperado();
		cooperado.setUsuario(usuario);
		cooperado.setCooperativa(cooperativa);
		return repository.save(cooperado);
	}

	public Optional<Cooperado> buscarPorUsuarioEmail(String email) {
		if (email == null || email.isBlank()) {
			return Optional.empty();
		}
		return repository.findByUsuario_EmailIgnoreCase(email.trim());
	}

	private void validarSenhas(String senha, String confirmacaoSenha) {
		if (senha == null || !senha.equals(confirmacaoSenha)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "As senhas não conferem");
		}
	}
}
