package com.coleta.monetiza.service;

import java.util.Objects;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.coleta.monetiza.model.PessoaFisica;
import com.coleta.monetiza.repository.PessoaFisicaRepository;

@Service
public class PessoaFisicaService extends AbstractService<PessoaFisica> {

	private final PessoaFisicaRepository repository;
	private final ContaService contaService;
	private final ValidacaoService validacaoService;

	public PessoaFisicaService(PessoaFisicaRepository repository, ContaService contaService,
			ValidacaoService validacaoService) {
		super(repository);
		this.repository = repository;
		this.contaService = contaService;
		this.validacaoService = validacaoService;
	}

	@Override
	@Transactional
	public PessoaFisica create(PessoaFisica pessoaFisica) {
		pessoaFisica.setCpf(validarCpf(pessoaFisica.getCpf(), null));
		pessoaFisica.setConta(contaService.prepararContaInicial(pessoaFisica.getConta()));
		validacaoService.validar(pessoaFisica);
		return super.create(pessoaFisica);
	}

	@Override
	@Transactional
	public boolean update(PessoaFisica pessoaFisica) {
		if (pessoaFisica == null || pessoaFisica.getId() == null) {
			return false;
		}

		Optional<PessoaFisica> pessoaEncontrada = repository.findById(pessoaFisica.getId());
		if (pessoaEncontrada.isEmpty()) {
			return false;
		}

		pessoaFisica.setCpf(validarCpf(pessoaFisica.getCpf(), pessoaFisica.getId()));
		if (pessoaFisica.getConta() == null) {
			pessoaFisica.setConta(contaService.prepararContaInicial(pessoaEncontrada.get().getConta()));
		} else if (!contaService.preservarSaldoAtual(pessoaFisica.getConta())) {
			return false;
		}

		validacaoService.validar(pessoaFisica);
		return super.update(pessoaFisica);
	}

	@Transactional
	public Optional<PessoaFisica> patch(PessoaFisica alteracoes) {
		if (alteracoes == null || alteracoes.getId() == null) {
			return Optional.empty();
		}

		Optional<PessoaFisica> pessoaEncontrada = repository.findById(alteracoes.getId());
		if (pessoaEncontrada.isEmpty()) {
			return Optional.empty();
		}

		PessoaFisica existente = pessoaEncontrada.get();
		if (alteracoes.getNome() != null) {
			existente.setNome(alteracoes.getNome());
		}
		if (alteracoes.getEndereco() != null) {
			existente.setEndereco(alteracoes.getEndereco());
		}
		if (alteracoes.getCpf() != null) {
			existente.setCpf(validarCpf(alteracoes.getCpf(), existente.getId()));
		}
		if (alteracoes.getProfissao() != null) {
			existente.setProfissao(alteracoes.getProfissao());
		}
		if (alteracoes.getConta() != null) {
			if (existente.getConta() == null) {
				existente.setConta(contaService.prepararContaInicial(alteracoes.getConta()));
			} else {
				contaService.mesclarAlteracoes(existente.getConta(), alteracoes.getConta());
			}
		} else if (existente.getConta() == null) {
			existente.setConta(contaService.prepararContaInicial(null));
		}

		validacaoService.validar(existente);
		repository.save(existente);
		return Optional.of(existente);
	}

	private String validarCpf(String cpf, Long idAtual) {
		String cpfNormalizado = DocumentoValidator.normalizarCpf(cpf);
		if (cpfNormalizado == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CPF inválido");
		}

		repository.findByCpf(cpfNormalizado)
				.filter(outro -> !Objects.equals(outro.getId(), idAtual))
				.ifPresent(outro -> {
					throw new ResponseStatusException(HttpStatus.CONFLICT, "CPF já cadastrado");
				});
		return cpfNormalizado;
	}
}
