package com.coleta.monetiza.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.lang.reflect.Field;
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
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.coleta.monetiza.model.Movimentacao;
import com.coleta.monetiza.model.TipoColeta;
import com.coleta.monetiza.model.TipoMovimentacao;
import com.coleta.monetiza.service.MovimentacaoService;

@ExtendWith(MockitoExtension.class)
@DisplayName("MovimentacaoController - endpoints")
class MovimentacaoControllerTest {

	@Mock
	private MovimentacaoService movimentacaoService;

	private MockMvc mockMvc;

	@BeforeEach
	void setup() throws Exception {
		MovimentacaoController controller = new MovimentacaoController();
		// Inject mock via reflection since service is private @Autowired
		Field field = MovimentacaoController.class.getDeclaredField("service");
		field.setAccessible(true);
		field.set(controller, movimentacaoService);

		mockMvc = MockMvcBuilders.standaloneSetup(controller)
				.setControllerAdvice(new com.coleta.monetiza.exception.GlobalExceptionHandler())
				.build();
	}

	@Nested
	@DisplayName("POST /api/movimentacao")
	class PostTests {

		@Test
		@DisplayName("Entrada válida retorna 201 com Location e corpo")
		void entradaValidaRetorna201() throws Exception {
			Movimentacao mov = new Movimentacao();
			mov.setId(1L);
			mov.setValor(BigDecimal.valueOf(50));
			mov.setTipo(TipoMovimentacao.ENTRADA);
			mov.setTipoColeta(TipoColeta.SECO);

			when(movimentacaoService.registrar(any(Movimentacao.class)))
					.thenReturn(Optional.of(mov));

			mockMvc.perform(post("/api/movimentacao")
							.contentType(MediaType.APPLICATION_JSON)
							.content("""
									{
										"valor": 50,
										"tipo": "ENTRADA",
										"tipoColeta": "SECO",
										"conta": { "id": 1 }
									}
									"""))
					.andExpect(status().isCreated())
					.andExpect(header().exists("Location"))
					.andExpect(jsonPath("$.id").value(1))
					.andExpect(jsonPath("$.valor").value(50))
					.andExpect(jsonPath("$.tipo").value("ENTRADA"))
					.andExpect(jsonPath("$.tipoColeta").value("SECO"));
		}

		@Test
		@DisplayName("Saída válida retorna 201")
		void saidaValidaRetorna201() throws Exception {
			Movimentacao mov = new Movimentacao();
			mov.setId(2L);
			mov.setValor(BigDecimal.valueOf(30));
			mov.setTipo(TipoMovimentacao.SAIDA);
			mov.setTipoColeta(TipoColeta.UMIDO);

			when(movimentacaoService.registrar(any(Movimentacao.class)))
					.thenReturn(Optional.of(mov));

			mockMvc.perform(post("/api/movimentacao")
							.contentType(MediaType.APPLICATION_JSON)
							.content("""
									{
										"valor": 30,
										"tipo": "SAIDA",
										"tipoColeta": "UMIDO",
										"conta": { "id": 1 }
									}
									"""))
					.andExpect(status().isCreated())
					.andExpect(jsonPath("$.tipo").value("SAIDA"));
		}

		@Test
		@DisplayName("Tipo de coleta inválido retorna 400")
		void tipoColetaInvalidoRetorna400() throws Exception {
			mockMvc.perform(post("/api/movimentacao")
							.contentType(MediaType.APPLICATION_JSON)
							.content("""
									{
										"valor": 50,
										"tipo": "ENTRADA",
										"tipoColeta": "INVALIDO",
										"conta": { "id": 1 }
									}
									"""))
					.andExpect(status().isBadRequest());
		}

		@Test
		@DisplayName("Tipo de movimentação inválido retorna 400")
		void tipoMovimentacaoInvalidoRetorna400() throws Exception {
			mockMvc.perform(post("/api/movimentacao")
							.contentType(MediaType.APPLICATION_JSON)
							.content("""
									{
										"valor": 50,
										"tipo": "INVALIDO",
										"tipoColeta": "SECO",
										"conta": { "id": 1 }
									}
									"""))
					.andExpect(status().isBadRequest());
		}

		@Test
		@DisplayName("Valor zero retorna 400")
		void valorZeroRetorna400() throws Exception {
			mockMvc.perform(post("/api/movimentacao")
							.contentType(MediaType.APPLICATION_JSON)
							.content("""
									{
										"valor": 0,
										"tipo": "ENTRADA",
										"tipoColeta": "SECO",
										"conta": { "id": 1 }
									}
									"""))
					.andExpect(status().isBadRequest());
		}

		@Test
		@DisplayName("Conta ausente retorna 400")
		void contaAusenteRetorna400() throws Exception {
			mockMvc.perform(post("/api/movimentacao")
							.contentType(MediaType.APPLICATION_JSON)
							.content("""
									{
										"valor": 50,
										"tipo": "ENTRADA",
										"tipoColeta": "SECO"
									}
									"""))
					.andExpect(status().isBadRequest());
		}

		@Test
		@DisplayName("Corpo JSON malformado retorna 400")
		void jsonMalformadoRetorna400() throws Exception {
			mockMvc.perform(post("/api/movimentacao")
							.contentType(MediaType.APPLICATION_JSON)
							.content("{ invalid json }"))
					.andExpect(status().isBadRequest())
					.andExpect(jsonPath("$.message").value("Corpo da requisição inválido ou mal formatado"));
		}
	}

	@Nested
	@DisplayName("GET /api/movimentacao")
	class GetTests {

		@Test
		@DisplayName("Lista todas as movimentações")
		void listarTodas() throws Exception {
			Movimentacao m1 = new Movimentacao();
			m1.setId(1L);
			m1.setValor(BigDecimal.valueOf(50));
			m1.setTipo(TipoMovimentacao.ENTRADA);

			Movimentacao m2 = new Movimentacao();
			m2.setId(2L);
			m2.setValor(BigDecimal.valueOf(30));
			m2.setTipo(TipoMovimentacao.SAIDA);

			when(movimentacaoService.findAll()).thenReturn(List.of(m1, m2));

			mockMvc.perform(get("/api/movimentacao"))
					.andExpect(status().isOk())
					.andExpect(jsonPath("$.length()").value(2))
					.andExpect(jsonPath("$[0].id").value(1))
					.andExpect(jsonPath("$[1].id").value(2));
		}

		@Test
		@DisplayName("Busca por ID existente retorna 200")
		void buscarPorIdExistente() throws Exception {
			Movimentacao m = new Movimentacao();
			m.setId(1L);
			m.setValor(BigDecimal.valueOf(50));
			m.setTipo(TipoMovimentacao.ENTRADA);

			when(movimentacaoService.findById(1L)).thenReturn(Optional.of(m));

			mockMvc.perform(get("/api/movimentacao/1"))
					.andExpect(status().isOk())
					.andExpect(jsonPath("$.id").value(1));
		}

		@Test
		@DisplayName("Busca por ID inexistente retorna 404")
		void buscarPorIdInexistente() throws Exception {
			when(movimentacaoService.findById(999L)).thenReturn(Optional.empty());

			mockMvc.perform(get("/api/movimentacao/999"))
					.andExpect(status().isNotFound());
		}
	}

	@Nested
	@DisplayName("GET /api/movimentacao/conta/{id}")
	class GetByContaTests {

		@Test
		@DisplayName("Lista movimentações da conta")
		void listarPorConta() throws Exception {
			Movimentacao m1 = new Movimentacao();
			m1.setId(1L);
			Movimentacao m2 = new Movimentacao();
			m2.setId(2L);

			when(movimentacaoService.listarMovimentacaoByContaId(1L)).thenReturn(List.of(m1, m2));

			mockMvc.perform(get("/api/movimentacao/conta/1"))
					.andExpect(status().isOk())
					.andExpect(jsonPath("$.length()").value(2));
		}
	}

	@Nested
	@DisplayName("DELETE /api/movimentacao/{id}")
	class DeleteTests {

		@Test
		@DisplayName("Excluir movimentação existente retorna 204")
		void excluirExistenteRetorna204() throws Exception {
			when(movimentacaoService.delete(1L)).thenReturn(true);

			mockMvc.perform(delete("/api/movimentacao/1"))
					.andExpect(status().isNoContent());
		}

		@Test
		@DisplayName("Excluir movimentação inexistente retorna 404")
		void excluirInexistenteRetorna404() throws Exception {
			when(movimentacaoService.delete(999L)).thenReturn(false);

			mockMvc.perform(delete("/api/movimentacao/999"))
					.andExpect(status().isNotFound());
		}
	}

	@Nested
	@DisplayName("Métodos não permitidos")
	class MethodNotAllowedTests {

		@Test
		@DisplayName("PUT retorna 405")
		void putRetorna405() throws Exception {
			mockMvc.perform(put("/api/movimentacao/1")
							.contentType(MediaType.APPLICATION_JSON)
							.content("{}"))
					.andExpect(status().isMethodNotAllowed());
		}

		@Test
		@DisplayName("PATCH retorna 405")
		void patchRetorna405() throws Exception {
			mockMvc.perform(patch("/api/movimentacao/1")
							.contentType(MediaType.APPLICATION_JSON)
							.content("{}"))
					.andExpect(status().isMethodNotAllowed());
		}
	}
}