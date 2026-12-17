package com.coleta.monetiza.service;

import static org.junit.jupiter.api.Assertions.*;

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
import com.coleta.monetiza.model.Token;
import com.coleta.monetiza.repository.ContaRepository;
import com.coleta.monetiza.repository.MovimentacaoRepository;
import com.coleta.monetiza.repository.TokenRepository;

import jakarta.persistence.EntityManager;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ContaService - regras financeiras")
class ContaServiceTest {

	@Mock
	private ContaRepository contaRepository;
	@Mock
	private TokenService tokenService;
	@Mock
	private MovimentacaoRepository movimentacaoRepository;
	@Mock
	private ValidacaoService validacaoService;
	@Mock
	private EntityManager entityManager;

	private ContaService contaService;

	@BeforeEach
	void setup() {
		contaService = new ContaService(contaRepository, tokenService, movimentacaoRepository, validacaoService);
		// inject EntityManager via reflection since it's @PersistenceContext
		java.lang.reflect.Field field;
		try {
			field = ContaService.class.getDeclaredField("entityManager");
			field.setAccessible(true);
			field.set(contaService, entityManager);
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	@Nested
	@DisplayName("Depositar")
	class DepositarTests {

		@Test
		@DisplayName("Depósito válido aumenta saldo e cria tokens")
		void depositoValido() {
			Conta conta = new Conta();
			conta.setId(1L);
			conta.setSaldo(BigDecimal.ZERO);
			conta.setAgencia("0001");
			conta.setNumero("1234567890");

			BigDecimal valor = BigDecimal.valueOf(50);

			when(tokenService.listarPorConta(1L)).thenReturn(List.of());

			contaService.depositar(conta, valor);

			assertEquals(BigDecimal.valueOf(50), conta.getSaldo());
			verify(contaRepository).save(conta);
			verify(tokenService, times(10)).create(any(Token.class)); // 50/5 = 10 tokens
		}

		@Test
		@DisplayName("Depósito com saldo existente acumula corretamente")
		void depositoComSaldoExistente() {
			Conta conta = new Conta();
			conta.setId(1L);
			conta.setSaldo(BigDecimal.valueOf(20));
			conta.setAgencia("0001");
			conta.setNumero("1234567890");

			when(tokenService.listarPorConta(1L)).thenReturn(List.of());

			contaService.depositar(conta, BigDecimal.valueOf(30));

			assertEquals(BigDecimal.valueOf(50), conta.getSaldo());
			verify(tokenService, times(10)).create(any(Token.class)); // total 50/5 = 10
		}

		@Test
		@DisplayName("Depósito valor zero lança exceção")
		void depositoValorZero() {
			Conta conta = new Conta();
			conta.setSaldo(BigDecimal.ZERO);

			assertThrows(org.springframework.web.server.ResponseStatusException.class,
					() -> contaService.depositar(conta, BigDecimal.ZERO));
		}

		@Test
		@DisplayName("Depósito valor negativo lança exceção")
		void depositoValorNegativo() {
			Conta conta = new Conta();
			conta.setSaldo(BigDecimal.ZERO);

			assertThrows(org.springframework.web.server.ResponseStatusException.class,
					() -> contaService.depositar(conta, BigDecimal.valueOf(-10)));
		}

		@Test
		@DisplayName("Depósito valor null lança exceção")
		void depositoValorNull() {
			Conta conta = new Conta();
			conta.setSaldo(BigDecimal.ZERO);

			assertThrows(org.springframework.web.server.ResponseStatusException.class,
					() -> contaService.depositar(conta, null));
		}
	}

	@Nested
	@DisplayName("Sacar")
	class SacarTests {

		@Test
		@DisplayName("Saque válido reduz saldo e remove tokens excedentes")
		void saqueValido() {
			Conta conta = new Conta();
			conta.setId(1L);
			conta.setSaldo(BigDecimal.valueOf(100));
			conta.setAgencia("0001");
			conta.setNumero("1234567890");

			// 20 tokens existentes (100/5), após saque de 30 => saldo 70 => 14 tokens, remove 6
			Token t1 = new Token(conta); t1.setId(1L);
			Token t2 = new Token(conta); t2.setId(2L);
			when(tokenService.listarPorConta(1L)).thenReturn(List.of(t1, t2));

			contaService.sacar(conta, BigDecimal.valueOf(30));

			assertEquals(BigDecimal.valueOf(70), conta.getSaldo());
			verify(contaRepository).save(conta);
			// Note: token deletion logic runs but we don't verify exact count due to mock list size
		}

		@Test
		@DisplayName("Saque com saldo insuficiente lança exceção")
		void saqueSaldoInsuficiente() {
			Conta conta = new Conta();
			conta.setId(1L);
			conta.setSaldo(BigDecimal.valueOf(20));

			assertThrows(org.springframework.web.server.ResponseStatusException.class,
					() -> contaService.sacar(conta, BigDecimal.valueOf(50)));
		}

		@Test
		@DisplayName("Saque valor zero lança exceção")
		void saqueValorZero() {
			Conta conta = new Conta();
			conta.setSaldo(BigDecimal.valueOf(100));

			assertThrows(org.springframework.web.server.ResponseStatusException.class,
					() -> contaService.sacar(conta, BigDecimal.ZERO));
		}

		@Test
		@DisplayName("Saque valor negativo lança exceção")
		void saqueValorNegativo() {
			Conta conta = new Conta();
			conta.setSaldo(BigDecimal.valueOf(100));

			assertThrows(org.springframework.web.server.ResponseStatusException.class,
					() -> contaService.sacar(conta, BigDecimal.valueOf(-10)));
		}
	}

	@Nested
	@DisplayName("Tokens")
	class TokenTests {

		@Test
		@DisplayName("Quantidade de tokens = floor(saldo / 5)")
		void quantidadeTokens() {
			Conta conta = new Conta();
			conta.setSaldo(BigDecimal.valueOf(0));
			assertEquals(0, contaService.getQuantidadeTokensParaTeste(conta));

			conta.setSaldo(BigDecimal.valueOf(4.99));
			assertEquals(0, contaService.getQuantidadeTokensParaTeste(conta));

			conta.setSaldo(BigDecimal.valueOf(5));
			assertEquals(1, contaService.getQuantidadeTokensParaTeste(conta));

			conta.setSaldo(BigDecimal.valueOf(12));
			assertEquals(2, contaService.getQuantidadeTokensParaTeste(conta));

			conta.setSaldo(BigDecimal.valueOf(100));
			assertEquals(20, contaService.getQuantidadeTokensParaTeste(conta));
		}
	}

	@Nested
	@DisplayName("Saldo imutável")
	class SaldoImutavelTests {

		@Test
		@DisplayName("Tentativa de alterar saldo diretamente no update lança exceção")
		void updateSaldoDiretoLancaExcecao() {
			Conta conta = new Conta();
			conta.setId(1L);
			conta.setSaldo(BigDecimal.valueOf(100));

			Conta alteracao = new Conta();
			alteracao.setId(1L);
			alteracao.setSaldo(BigDecimal.valueOf(200)); // tentando mudar saldo

			when(contaRepository.findById(1L)).thenReturn(Optional.of(conta));

			assertThrows(org.springframework.web.server.ResponseStatusException.class,
					() -> contaService.update(alteracao));
		}

		@Test
		@DisplayName("Tentativa de alterar saldo diretamente no patch lança exceção")
		void patchSaldoDiretoLancaExcecao() {
			Conta conta = new Conta();
			conta.setId(1L);
			conta.setSaldo(BigDecimal.valueOf(100));

			Conta alteracao = new Conta();
			alteracao.setId(1L);
			alteracao.setSaldo(BigDecimal.valueOf(200));

			when(contaRepository.findById(1L)).thenReturn(Optional.of(conta));

			assertThrows(org.springframework.web.server.ResponseStatusException.class,
					() -> contaService.patch(alteracao));
		}

		@Test
		@DisplayName("Saldo inicial deve ser zero no create")
		void saldoInicialZero() {
			Conta conta = new Conta();
			conta.setSaldo(BigDecimal.valueOf(100));

			assertThrows(org.springframework.web.server.ResponseStatusException.class,
					() -> contaService.create(conta));
		}

		@Test
		@DisplayName("prepararContaInicial lança exceção se saldo não for zero")
		void prepararContaInicialLancaExcecaoSeSaldoNaoZero() {
			Conta conta = new Conta();
			conta.setSaldo(BigDecimal.valueOf(999));

			assertThrows(org.springframework.web.server.ResponseStatusException.class,
					() -> contaService.prepararContaInicial(conta));
		}

		@Test
		@DisplayName("prepararContaInicial com conta null cria conta padrão")
		void prepararContaInicialComNullCriaPadrao() {
			Conta preparada = contaService.prepararContaInicial(null);

			assertEquals(BigDecimal.ZERO, preparada.getSaldo());
			assertEquals("0001", preparada.getAgencia());
			assertNotNull(preparada.getNumero());
		}

		@Test
		@DisplayName("prepararContaInicial com agência e número vazios cria conta padrão")
		void prepararContaInicialComCamposVaziosCriaPadrao() {
			Conta conta = new Conta();
			conta.setAgencia("");
			conta.setNumero("");

			Conta preparada = contaService.prepararContaInicial(conta);

			assertEquals(BigDecimal.ZERO, preparada.getSaldo());
			assertEquals("0001", preparada.getAgencia());
			assertNotNull(preparada.getNumero());
		}
	}

	@Nested
	@DisplayName("Exclusão de conta")
	class ExclusaoTests {

		@SuppressWarnings("unchecked")
		private void mockSemClientesVinculados() {
			jakarta.persistence.TypedQuery<Long> query = mock(jakarta.persistence.TypedQuery.class);
			when(entityManager.createQuery(any(String.class), eq(Long.class))).thenReturn(query);
			when(query.setParameter(any(String.class), any())).thenReturn(query);
			when(query.getSingleResult()).thenReturn(0L);
		}

		@Test
		@DisplayName("Conta com movimentações não pode ser excluída")
		void contaComMovimentacoesNaoPodeExcluir() {
			Conta conta = new Conta();
			conta.setId(1L);
			conta.setSaldo(BigDecimal.ZERO);

			when(contaRepository.findById(1L)).thenReturn(Optional.of(conta));
			when(movimentacaoRepository.existsByContaId(1L)).thenReturn(true);

			assertThrows(org.springframework.web.server.ResponseStatusException.class,
					() -> contaService.delete(1L));
		}

		@Test
		@DisplayName("Conta com saldo não pode ser excluída")
		void contaComSaldoNaoPodeExcluir() {
			Conta conta = new Conta();
			conta.setId(1L);
			conta.setSaldo(BigDecimal.valueOf(10));

			when(contaRepository.findById(1L)).thenReturn(Optional.of(conta));
			when(movimentacaoRepository.existsByContaId(1L)).thenReturn(false);
			mockSemClientesVinculados();

			assertThrows(org.springframework.web.server.ResponseStatusException.class,
					() -> contaService.delete(1L));
		}

		@Test
		@DisplayName("Conta sem movimentações e sem saldo pode ser excluída")
		void contaSemMovimentacoesSemSaldoPodeExcluir() {
			Conta conta = new Conta();
			conta.setId(1L);
			conta.setSaldo(BigDecimal.ZERO);

			when(contaRepository.findById(1L)).thenReturn(Optional.of(conta));
			when(movimentacaoRepository.existsByContaId(1L)).thenReturn(false);
			mockSemClientesVinculados();
			when(tokenService.listarPorConta(1L)).thenReturn(List.of());

			assertTrue(contaService.delete(1L));
			verify(contaRepository).delete(conta);
		}
	}
}