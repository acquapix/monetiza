package com.coleta.monetiza.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.coleta.monetiza.model.Beneficio;
import com.coleta.monetiza.model.Destinador;
import com.coleta.monetiza.model.ResgateBeneficio;
import com.coleta.monetiza.repository.BeneficioRepository;
import com.coleta.monetiza.repository.ResgateBeneficioRepository;

@Service
public class BeneficioService extends AbstractService<Beneficio> {

	private final BeneficioRepository repository;
	private final ResgateBeneficioRepository resgateRepository;
	private final DestinadorService destinadorService;

	public BeneficioService(BeneficioRepository repository, ResgateBeneficioRepository resgateRepository,
			DestinadorService destinadorService) {
		super(repository);
		this.repository = repository;
		this.resgateRepository = resgateRepository;
		this.destinadorService = destinadorService;
	}

	public List<Beneficio> listarAtivos() {
		return repository.findByAtivoTrueOrderByCustoTokensAsc();
	}

	@Transactional
	public ResgateBeneficio resgatar(Destinador destinador, Long beneficioId) {
		if (destinador == null || destinador.getId() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Destinador inválido");
		}
		if (beneficioId == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O benefício é obrigatório");
		}

		Beneficio beneficio = repository.findById(beneficioId)
				.filter(Beneficio::isAtivo)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Benefício não encontrado"));

		int tokensAtuais = destinador.getTokens() != null ? destinador.getTokens() : 0;
		if (tokensAtuais < beneficio.getCustoTokens()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Tokens insuficientes para resgatar este benefício");
		}

		destinadorService.debitarTokens(destinador, beneficio.getCustoTokens());

		ResgateBeneficio resgate = new ResgateBeneficio();
		resgate.setDestinador(destinador);
		resgate.setBeneficio(beneficio);
		resgate.setTokensUtilizados(beneficio.getCustoTokens());
		resgate.setData(LocalDateTime.now());
		return resgateRepository.save(resgate);
	}

	public List<ResgateBeneficio> listarResgates(Long destinadorId) {
		return resgateRepository.findByDestinadorIdOrderByDataDesc(destinadorId);
	}

	@Transactional
	public Beneficio criarPadrao(String nome, String descricao, int custoTokens) {
		return repository.findByNomeIgnoreCase(nome)
				.orElseGet(() -> {
					Beneficio beneficio = new Beneficio();
					beneficio.setNome(nome);
					beneficio.setDescricao(descricao);
					beneficio.setCustoTokens(custoTokens);
					beneficio.setAtivo(true);
					return repository.save(beneficio);
				});
	}
}
