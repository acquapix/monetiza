package com.coleta.monetiza.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.coleta.monetiza.model.Conta;
import com.coleta.monetiza.model.Token;
import com.coleta.monetiza.repository.ContaRepository;
import com.coleta.monetiza.repository.MovimentacaoRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Service
public class ContaService extends AbstractService<Conta> {

	private static final BigDecimal VALOR_POR_TOKEN = BigDecimal.valueOf(5);

	private final ContaRepository repository;
	private final TokenService tokenService;
	private final MovimentacaoRepository movimentacaoRepository;
	private final ValidacaoService validacaoService;

	@PersistenceContext
	private EntityManager entityManager;

	public ContaService(ContaRepository repository, TokenService tokenService,
			MovimentacaoRepository movimentacaoRepository, ValidacaoService validacaoService) {
		super(repository);
		this.repository = repository;
		this.tokenService = tokenService;
		this.movimentacaoRepository = movimentacaoRepository;
		this.validacaoService = validacaoService;
	}

	@Override
	@Transactional
	public Conta create(Conta conta) {
		validarSaldoInicial(conta);
		validacaoService.validar(conta);
		return repository.save(conta);
	}

	@Override
	@Transactional
	public boolean update(Conta conta) {
		if (!preservarSaldoAtual(conta)) {
			return false;
		}
		validacaoService.validar(conta);
		repository.save(conta);
		return true;
	}

	@Transactional
	public Optional<Conta> patch(Conta alteracoes) {
		if (alteracoes == null || alteracoes.getId() == null) {
			return Optional.empty();
		}

		Optional<Conta> contaEncontrada = repository.findById(alteracoes.getId());
		if (contaEncontrada.isEmpty()) {
			return Optional.empty();
		}

		Conta existente = contaEncontrada.get();
		mesclarAlteracoes(existente, alteracoes);
		repository.save(existente);
		return Optional.of(existente);
	}

	@Transactional
	public void mesclarAlteracoes(Conta existente, Conta alteracoes) {
		if (existente == null || alteracoes == null) {
			return;
		}

		if (alteracoes.getAgencia() != null) {
			existente.setAgencia(alteracoes.getAgencia());
		}
		if (alteracoes.getNumero() != null) {
			existente.setNumero(alteracoes.getNumero());
		}
		if (alteracoes.getSaldo() != null
				&& alteracoes.getSaldo().compareTo(saldoAtual(existente)) != 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"O saldo da conta não pode ser alterado diretamente; utilize movimentações");
		}

		validacaoService.validar(existente);
	}

	public void validarSaldoInicial(Conta conta) {
		if (conta == null) {
			return;
		}
		if (conta.getSaldo() != null && conta.getSaldo().signum() != 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"O saldo inicial da conta deve ser zero; utilize movimentações");
		}
		conta.setSaldo(BigDecimal.ZERO);
	}

	public Conta prepararContaInicial(Conta conta) {
		if (conta == null) {
			return criarContaPadrao();
		}

		validarSaldoInicial(conta);
		boolean agenciaVazia = conta.getAgencia() == null || conta.getAgencia().isBlank();
		boolean numeroVazio = conta.getNumero() == null || conta.getNumero().isBlank();
		if (agenciaVazia && numeroVazio) {
			return criarContaPadrao();
		}

		validacaoService.validar(conta);
		return conta;
	}

	private Conta criarContaPadrao() {
		Conta conta = new Conta();
		conta.setAgencia("0001");
		conta.setNumero(UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase());
		conta.setSaldo(BigDecimal.ZERO);
		return conta;
	}

	public boolean preservarSaldoAtual(Conta conta) {
		if (conta == null || conta.getId() == null) {
			return false;
		}

		Optional<Conta> contaExistente = repository.findById(conta.getId());
		if (contaExistente.isEmpty()) {
			return false;
		}

		BigDecimal saldoAtual = contaExistente.get().getSaldo();
		if (conta.getSaldo() != null && conta.getSaldo().compareTo(saldoAtual) != 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"O saldo da conta não pode ser alterado diretamente; utilize movimentações");
		}

		conta.setSaldo(saldoAtual);
		validacaoService.validar(conta);
		return true;
	}

	@Override
	@Transactional
	public boolean delete(Long id) {
		if (id == null) {
			return false;
		}

		Optional<Conta> contaEncontrada = repository.findById(id);
		if (contaEncontrada.isEmpty()) {
			return false;
		}

		if (movimentacaoRepository.existsByContaId(id)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"Conta possui movimentações vinculadas e não pode ser excluída");
		}

		if (existeClienteVinculado(id)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"Conta possui clientes vinculados e não pode ser excluída");
		}

		Conta conta = contaEncontrada.get();
		if (conta.getSaldo() != null && conta.getSaldo().signum() != 0) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"Conta possui saldo e não pode ser excluída");
		}

		List<Token> tokens = tokenService.listarPorConta(id);
		for (Token token : tokens) {
			tokenService.delete(token.getId());
		}

		repository.delete(conta);
		return true;
	}

	private boolean existeClienteVinculado(Long contaId) {
		Long total = entityManager
				.createQuery("select count(c) from Cliente c where c.conta.id = :contaId", Long.class)
				.setParameter("contaId", contaId)
				.getSingleResult();
		return total != null && total > 0;
	}

	@Transactional
	public void depositar(Conta conta, BigDecimal valor) {
		validarValor(valor);

		BigDecimal novoSaldo = saldoAtual(conta).add(valor);
		conta.setSaldo(novoSaldo);
		repository.save(conta);

		sincronizarTokens(conta, novoSaldo);
	}

	@Transactional
	public void sacar(Conta conta, BigDecimal valor) {
		validarValor(valor);

		BigDecimal novoSaldo = saldoAtual(conta).subtract(valor);
		if (novoSaldo.signum() < 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Saldo insuficiente");
		}

		conta.setSaldo(novoSaldo);
		repository.save(conta);

		sincronizarTokens(conta, novoSaldo);
	}

	private void validarValor(BigDecimal valor) {
		if (valor == null || valor.signum() <= 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O valor deve ser maior que zero");
		}
	}

	private BigDecimal saldoAtual(Conta conta) {
		return conta.getSaldo() != null ? conta.getSaldo() : BigDecimal.ZERO;
	}

	private void sincronizarTokens(Conta conta, BigDecimal saldo) {
		int tokensDesejados = quantidadeTokens(saldo);
		List<Token> tokensAtuais = tokenService.listarPorConta(conta.getId());
		int diferenca = tokensDesejados - tokensAtuais.size();

		if (diferenca > 0) {
			for (int i = 0; i < diferenca; i++) {
				tokenService.create(new Token(conta));
			}
		} else if (diferenca < 0) {
			for (int i = 0; i < -diferenca; i++) {
				tokenService.delete(tokensAtuais.get(i).getId());
			}
		}
	}

	private int quantidadeTokens(BigDecimal saldo) {
		return saldo.divideToIntegralValue(VALOR_POR_TOKEN).intValue();
	}

	// Package-private para testes
	int getQuantidadeTokensParaTeste(Conta conta) {
		return quantidadeTokens(saldoAtual(conta));
	}
}
