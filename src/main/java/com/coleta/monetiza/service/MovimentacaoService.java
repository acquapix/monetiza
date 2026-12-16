package com.coleta.monetiza.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.coleta.monetiza.model.Conta;
import com.coleta.monetiza.model.Movimentacao;
import com.coleta.monetiza.model.TipoMovimentacao;
import com.coleta.monetiza.repository.MovimentacaoRepository;

@Service
public class MovimentacaoService extends AbstractService<Movimentacao> {
	private final MovimentacaoRepository repository;
	private final ContaService contaService;
	private final ValidacaoService validacaoService;

	public MovimentacaoService(MovimentacaoRepository repository, ContaService contaService,
			ValidacaoService validacaoService) {
		super(repository);
		this.repository = repository;
		this.contaService = contaService;
		this.validacaoService = validacaoService;
	}

	public List<Movimentacao> listarMovimentacaoByContaId(Long contaId) {
        return repository.findAllByContaId(contaId);
    }

	@Transactional
	public Optional<Movimentacao> registrar(Movimentacao movimentacao) {
		validacaoService.validar(movimentacao);

		Conta contaReferencia = movimentacao.getConta();
		if (contaReferencia == null || contaReferencia.getId() == null) {
			return Optional.empty();
		}

		Optional<Conta> contaEncontrada = contaService.findById(contaReferencia.getId());
		if (contaEncontrada.isEmpty()) {
			return Optional.empty();
		}

		Conta conta = contaEncontrada.get();
		if (movimentacao.getTipo() == TipoMovimentacao.ENTRADA) {
			contaService.depositar(conta, movimentacao.getValor());
		} else if (movimentacao.getTipo() == TipoMovimentacao.SAIDA) {
			contaService.sacar(conta, movimentacao.getValor());
		}

		movimentacao.setConta(conta);
		create(movimentacao);
		return Optional.of(movimentacao);
	}

	@Override
	@Transactional
	public boolean delete(Long id) {
		if (id == null) {
			return false;
		}

		Optional<Movimentacao> movimentacaoEncontrada = repository.findById(id);
		if (movimentacaoEncontrada.isEmpty()) {
			return false;
		}

		Movimentacao movimentacao = movimentacaoEncontrada.get();
		Conta conta = movimentacao.getConta();

		if (conta != null) {
			if (movimentacao.getTipo() == TipoMovimentacao.ENTRADA) {
				contaService.sacar(conta, movimentacao.getValor());
			} else if (movimentacao.getTipo() == TipoMovimentacao.SAIDA) {
				contaService.depositar(conta, movimentacao.getValor());
			}
		}

		repository.delete(movimentacao);
		return true;
	}
}
