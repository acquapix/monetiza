package com.coleta.monetiza.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.coleta.monetiza.model.Conta;
import com.coleta.monetiza.model.Movimentacao;
import com.coleta.monetiza.model.TipoColeta;
import com.coleta.monetiza.model.TipoMovimentacao;
import com.coleta.monetiza.repository.MovimentacaoRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("MovimentacaoService - transações e estorno")
class MovimentacaoServiceTest {

	@Mock
	private MovimentacaoRepository movimentacaoRepository;
	@Mock
	private ContaService contaService;
	@Mock
	private ValidacaoService validacaoService;

	private MovimentacaoService movimentacaoService;

	@BeforeEach
	void setup() {
		movimentacaoService = new MovimentacaoService(movimentacaoRepository, contaService, validacaoService);
		// Mock findById on contaService (inherited from AbstractService)
		when(contaService.findById(anyLong())).thenReturn(Optional.empty());
	}

	@Nested
	@DisplayName("Registrar movimentação - ENTRADA (depósito)")
	class EntradaTests {

		@Test
		@DisplayName("Entrada válida cria movimentação e deposita na conta")
		void entradaValida() {
			Conta conta = new Conta();
			conta.setId(1L);
			conta.setSaldo(BigDecimal.ZERO);

			Movimentacao mov = new Movimentacao();
			mov.setValor(BigDecimal.valueOf(50));
			mov.setTipo(TipoMovimentacao.ENTRADA);
			mov.setTipoColeta(TipoColeta.SECO);
			mov.setConta(conta);

			when(contaService.findById(1L)).thenReturn(Optional.of(conta));
			when(movimentacaoRepository.save(any(Movimentacao.class)))
					.thenAnswer(inv -> inv.getArgument(0));
			doNothing().when(contaService).depositar(conta, BigDecimal.valueOf(50));

			Optional<Movimentacao> resultado = movimentacaoService.registrar(mov);

			assertTrue(resultado.isPresent());
			assertEquals(BigDecimal.valueOf(50), resultado.get().getValor());
			assertEquals(TipoMovimentacao.ENTRADA, resultado.get().getTipo());
			verify(contaService).depositar(conta, BigDecimal.valueOf(50));
			verify(movimentacaoRepository).save(any(Movimentacao.class));
		}

		@Test
		@DisplayName("Entrada com conta inexistente retorna empty")
		void entradaContaInexistente() {
			Conta conta = new Conta();
			conta.setId(999L); // não existe

			Movimentacao mov = new Movimentacao();
			mov.setValor(BigDecimal.valueOf(50));
			mov.setTipo(TipoMovimentacao.ENTRADA);
			mov.setTipoColeta(TipoColeta.SECO);
			mov.setConta(conta);

			when(contaService.findById(999L)).thenReturn(Optional.empty());
			when(movimentacaoRepository.save(any(Movimentacao.class)))
					.thenAnswer(inv -> inv.getArgument(0));

			Optional<Movimentacao> resultado = movimentacaoService.registrar(mov);

			assertFalse(resultado.isPresent());
		}
	}

	@Nested
	@DisplayName("Registrar movimentação - SAIDA (saque)")
	class SaidaTests {

		@Test
		@DisplayName("Saída válida cria movimentação e saca da conta")
		void saidaValida() {
			Conta conta = new Conta();
			conta.setId(1L);
			conta.setSaldo(BigDecimal.valueOf(100));

			Movimentacao mov = new Movimentacao();
			mov.setValor(BigDecimal.valueOf(30));
			mov.setTipo(TipoMovimentacao.SAIDA);
			mov.setTipoColeta(TipoColeta.UMIDO);
			mov.setConta(conta);

			when(contaService.findById(1L)).thenReturn(Optional.of(conta));
			when(movimentacaoRepository.save(any(Movimentacao.class)))
					.thenAnswer(inv -> inv.getArgument(0));
			doNothing().when(contaService).sacar(conta, BigDecimal.valueOf(30));

			Optional<Movimentacao> resultado = movimentacaoService.registrar(mov);

			assertTrue(resultado.isPresent());
			assertEquals(BigDecimal.valueOf(30), resultado.get().getValor());
			assertEquals(TipoMovimentacao.SAIDA, resultado.get().getTipo());
			verify(contaService).sacar(conta, BigDecimal.valueOf(30));
		}

		@Test
		@DisplayName("Saída com saldo insuficiente propaga exceção do ContaService")
		void saidaSaldoInsuficiente() {
			Conta conta = new Conta();
			conta.setId(1L);
			conta.setSaldo(BigDecimal.valueOf(10));

			Movimentacao mov = new Movimentacao();
			mov.setValor(BigDecimal.valueOf(50));
			mov.setTipo(TipoMovimentacao.SAIDA);
			mov.setTipoColeta(TipoColeta.SECO);
			mov.setConta(conta);

			when(contaService.findById(1L)).thenReturn(Optional.of(conta));
			doThrow(new org.springframework.web.server.ResponseStatusException(
					org.springframework.http.HttpStatus.BAD_REQUEST, "Saldo insuficiente"))
					.when(contaService).sacar(conta, BigDecimal.valueOf(50));

			assertThrows(org.springframework.web.server.ResponseStatusException.class,
					() -> movimentacaoService.registrar(mov));
		}
	}

	@Nested
	@DisplayName("Estorno (exclusão de movimentação)")
	class EstornoTests {

		@Test
		@DisplayName("Excluir entrada estorna depósito (saca o valor)")
		void excluirEntradaEestorna() {
			Conta conta = new Conta();
			conta.setId(1L);
			conta.setSaldo(BigDecimal.valueOf(50));

			Movimentacao mov = new Movimentacao();
			mov.setId(1L);
			mov.setValor(BigDecimal.valueOf(50));
			mov.setTipo(TipoMovimentacao.ENTRADA);
			mov.setConta(conta);

			when(movimentacaoRepository.findById(1L)).thenReturn(Optional.of(mov));
			doNothing().when(contaService).sacar(conta, BigDecimal.valueOf(50));
			doNothing().when(movimentacaoRepository).delete(mov);

			boolean resultado = movimentacaoService.delete(1L);

			assertTrue(resultado);
			verify(contaService).sacar(conta, BigDecimal.valueOf(50)); // estorna depositando -> saca
			verify(movimentacaoRepository).delete(mov);
		}

		@Test
		@DisplayName("Excluir saída estorna saque (deposita o valor)")
		void excluirSaidaEestorna() {
			Conta conta = new Conta();
			conta.setId(1L);
			conta.setSaldo(BigDecimal.valueOf(20)); // após saque de 30 de 50

			Movimentacao mov = new Movimentacao();
			mov.setId(1L);
			mov.setValor(BigDecimal.valueOf(30));
			mov.setTipo(TipoMovimentacao.SAIDA);
			mov.setConta(conta);

			when(movimentacaoRepository.findById(1L)).thenReturn(Optional.of(mov));
			doNothing().when(contaService).depositar(conta, BigDecimal.valueOf(30));
			doNothing().when(movimentacaoRepository).delete(mov);

			boolean resultado = movimentacaoService.delete(1L);

			assertTrue(resultado);
			verify(contaService).depositar(conta, BigDecimal.valueOf(30)); // estorna saque -> deposita
			verify(movimentacaoRepository).delete(mov);
		}

		@Test
		@DisplayName("Excluir movimentação inexistente retorna false")
		void excluirInexistente() {
			when(movimentacaoRepository.findById(999L)).thenReturn(Optional.empty());

			boolean resultado = movimentacaoService.delete(999L);

			assertFalse(resultado);
			verify(movimentacaoRepository, never()).delete(any());
		}
	}

	@Nested
	@DisplayName("Listagem")
	class ListagemTests {

		@Test
		@DisplayName("Listar movimentações por conta")
		void listarPorConta() {
			Conta conta = new Conta();
			conta.setId(1L);

			Movimentacao m1 = new Movimentacao();
			m1.setId(1L);
			m1.setConta(conta);
			Movimentacao m2 = new Movimentacao();
			m2.setId(2L);
			m2.setConta(conta);

			when(movimentacaoRepository.findAllByContaId(1L)).thenReturn(List.of(m1, m2));

			List<Movimentacao> resultado = movimentacaoService.listarMovimentacaoByContaId(1L);

			assertEquals(2, resultado.size());
			verify(movimentacaoRepository).findAllByContaId(1L);
		}
	}
}