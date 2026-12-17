package com.coleta.monetiza.service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.coleta.monetiza.model.PessoaJuridica;
import com.coleta.monetiza.repository.PessoaJuridicaRepository;

@Service
public class PessoaJuridicaService extends AbstractService<PessoaJuridica> {

	private final PessoaJuridicaRepository pessoaJuridicaRepository;
	private final ContaService contaService;
	private final ValidacaoService validacaoService;

	public PessoaJuridicaService(PessoaJuridicaRepository repository, ContaService contaService,
			ValidacaoService validacaoService) {
		super(repository);
		this.pessoaJuridicaRepository = repository;
		this.contaService = contaService;
		this.validacaoService = validacaoService;
	}

	@Override
	@Transactional
	public PessoaJuridica create(PessoaJuridica pessoaJuridica) {
		pessoaJuridica.setCnpj(validarCnpj(pessoaJuridica.getCnpj(), null));
		pessoaJuridica.setConta(contaService.prepararContaInicial(pessoaJuridica.getConta()));
		validacaoService.validar(pessoaJuridica);
		return super.create(pessoaJuridica);
	}

	@Override
	@Transactional
	public boolean update(PessoaJuridica pessoaJuridica) {
		if (pessoaJuridica == null || pessoaJuridica.getId() == null) {
			return false;
		}

		Optional<PessoaJuridica> pessoaEncontrada = pessoaJuridicaRepository.findById(pessoaJuridica.getId());
		if (pessoaEncontrada.isEmpty()) {
			return false;
		}

		pessoaJuridica.setCnpj(validarCnpj(pessoaJuridica.getCnpj(), pessoaJuridica.getId()));
		if (pessoaJuridica.getConta() == null) {
			pessoaJuridica.setConta(contaService.prepararContaInicial(pessoaEncontrada.get().getConta()));
		} else if (!contaService.preservarSaldoAtual(pessoaJuridica.getConta())) {
			return false;
		}

		validacaoService.validar(pessoaJuridica);
		return super.update(pessoaJuridica);
	}

	@Transactional
	public Optional<PessoaJuridica> patch(PessoaJuridica alteracoes) {
		if (alteracoes == null || alteracoes.getId() == null) {
			return Optional.empty();
		}

		Optional<PessoaJuridica> pessoaEncontrada = pessoaJuridicaRepository.findById(alteracoes.getId());
		if (pessoaEncontrada.isEmpty()) {
			return Optional.empty();
		}

		PessoaJuridica existente = pessoaEncontrada.get();
		if (alteracoes.getNome() != null) {
			existente.setNome(alteracoes.getNome());
		}
		if (alteracoes.getEndereco() != null) {
			existente.setEndereco(alteracoes.getEndereco());
		}
		if (alteracoes.getCnpj() != null) {
			existente.setCnpj(validarCnpj(alteracoes.getCnpj(), existente.getId()));
		}
		if (alteracoes.getRamoAtividade() != null) {
			existente.setRamoAtividade(alteracoes.getRamoAtividade());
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
		pessoaJuridicaRepository.save(existente);
		return Optional.of(existente);
	}

	public List<PessoaJuridica> buscarPorRamoAtividade(String ramoAtividade) {
        return pessoaJuridicaRepository.findByRamoAtividadeContainingIgnoreCase(ramoAtividade);
    }

	public Optional<PessoaJuridica> buscarPorCnpj(String cnpj) {
		return pessoaJuridicaRepository.findByCnpj(cnpj);
	}

	public boolean existePorCnpj(String cnpj) {
		return pessoaJuridicaRepository.existsByCnpj(cnpj);
	}

	private String validarCnpj(String cnpj, Long idAtual) {
		String cnpjNormalizado = DocumentoValidator.normalizarCnpj(cnpj);
		if (cnpjNormalizado == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CNPJ inválido");
		}

		pessoaJuridicaRepository.findByCnpj(cnpjNormalizado)
				.filter(outro -> !Objects.equals(outro.getId(), idAtual))
				.ifPresent(outro -> {
					throw new ResponseStatusException(HttpStatus.CONFLICT, "CNPJ já cadastrado");
				});
		return cnpjNormalizado;
	}
}
