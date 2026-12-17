package com.coleta.monetiza.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.lang.reflect.Field;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import com.coleta.monetiza.model.PessoaFisica;
import com.coleta.monetiza.model.PessoaJuridica;
import com.coleta.monetiza.model.Usuario;
import com.coleta.monetiza.security.AuthInterceptor;
import com.coleta.monetiza.service.JwtService;
import com.coleta.monetiza.service.MovimentacaoService;
import com.coleta.monetiza.service.PessoaFisicaService;
import com.coleta.monetiza.service.PessoaJuridicaService;
import com.coleta.monetiza.service.UsuarioService;

@ExtendWith(MockitoExtension.class)
@DisplayName("PageController - fluxo web de cadastro PF/PJ")
class PageControllerTest {

	@Mock
	private PessoaFisicaService pessoaFisicaService;

	@Mock
	private PessoaJuridicaService pessoaJuridicaService;

	@Mock
	private MovimentacaoService movimentacaoService;

	@Mock
	private UsuarioService usuarioService;

	@Mock
	private JwtService jwtService;

	private MockMvc mockMvc;

	@BeforeEach
	void setup() throws Exception {
		PageController pageController = new PageController();
		setField(pageController, "pessoaFisicaService", pessoaFisicaService);
		setField(pageController, "pessoaJuridicaService", pessoaJuridicaService);
		setField(pageController, "movimentacaoService", movimentacaoService);
		setField(pageController, "usuarioService", usuarioService);

		LoginController loginController = new LoginController();
		setField(loginController, "usuarioService", usuarioService);

		AuthInterceptor authInterceptor = new AuthInterceptor();
		setField(authInterceptor, "jwtService", jwtService);

		InternalResourceViewResolver viewResolver = new InternalResourceViewResolver();
		viewResolver.setPrefix("/WEB-INF/views/");
		viewResolver.setSuffix(".html");

		mockMvc = MockMvcBuilders.standaloneSetup(pageController, loginController)
				.setViewResolvers(viewResolver)
				.addInterceptors(authInterceptor)
				.build();
	}

	private static void setField(Object target, String name, Object value) throws Exception {
		Field field = target.getClass().getDeclaredField(name);
		field.setAccessible(true);
		field.set(target, value);
	}

	private static MockHttpSession sessaoAutenticada() {
		MockHttpSession session = new MockHttpSession();
		session.setAttribute("usuarioEmail", "teste@teste.com");
		return session;
	}

	@Nested
	@DisplayName("GET /cadastroclientepf e /cadastroclientepj")
	class GetTests {

		@ParameterizedTest
		@ValueSource(strings = {
				"/principal",
				"/feed",
				"/perfil",
				"/cadastroclientepf",
				"/cadastroclientepj",
				"/cadastrocolabora",
				"/buscar",
				"/cadastrarcoleta"
		})
		@DisplayName("Páginas do sistema sem sessão redirecionam para o login com aviso")
		void paginasProtegidasSemSessaoRedirecionam(String path) throws Exception {
			mockMvc.perform(get(path))
					.andExpect(status().is3xxRedirection())
					.andExpect(redirectedUrl("/?loginObrigatorio=true"));
		}

		@Test
		@DisplayName("Página principal com sessão exibe opções do sistema")
		void principalComSessao() throws Exception {
			mockMvc.perform(get("/principal").session(sessaoAutenticada()))
					.andExpect(status().isOk())
					.andExpect(view().name("principal"));
		}

		@Test
		@DisplayName("Feed com sessão é acessível")
		void feedComSessao() throws Exception {
			mockMvc.perform(get("/feed").session(sessaoAutenticada()))
					.andExpect(status().isOk())
					.andExpect(view().name("feed"));
		}

		@Test
		@DisplayName("PF com sessão exibe formulário com conta inicializada")
		void pfComSessaoExibeFormulario() throws Exception {
			MvcResult result = mockMvc.perform(get("/cadastroclientepf").session(sessaoAutenticada()))
					.andExpect(status().isOk())
					.andExpect(view().name("cadastroclientepf"))
					.andExpect(model().attributeExists("cliente"))
					.andReturn();

			PessoaFisica cliente = (PessoaFisica) result.getModelAndView().getModel().get("cliente");
			assertNotNull(cliente);
			assertNotNull(cliente.getConta());
		}

		@Test
		@DisplayName("PJ com sessão exibe formulário com conta inicializada")
		void pjComSessaoExibeFormulario() throws Exception {
			MvcResult result = mockMvc.perform(get("/cadastroclientepj").session(sessaoAutenticada()))
					.andExpect(status().isOk())
					.andExpect(view().name("cadastroclientepj"))
					.andExpect(model().attributeExists("cliente"))
					.andReturn();

			PessoaJuridica cliente = (PessoaJuridica) result.getModelAndView().getModel().get("cliente");
			assertNotNull(cliente);
			assertNotNull(cliente.getConta());
		}
	}

	@Nested
	@DisplayName("POST sem sessão")
	class PostSemSessaoTests {

		@Test
		@DisplayName("PF sem sessão é redirecionado e não cadastra")
		void pfSemSessaoNaoCadastra() throws Exception {
			mockMvc.perform(post("/cadastroclientepf")
					.param("nome", "João")
					.param("endereco", "Rua X")
					.param("cpf", "52998224725")
					.param("conta.agencia", "0001")
					.param("conta.numero", "123456"))
					.andExpect(status().is3xxRedirection())
					.andExpect(redirectedUrl("/?loginObrigatorio=true"));

			verifyNoInteractions(pessoaFisicaService);
		}

		@Test
		@DisplayName("PJ sem sessão é redirecionado e não cadastra")
		void pjSemSessaoNaoCadastra() throws Exception {
			mockMvc.perform(post("/cadastroclientepj")
					.param("nome", "Cooperativa")
					.param("endereco", "Av Y")
					.param("cnpj", "11222333000181")
					.param("conta.agencia", "0001")
					.param("conta.numero", "654321"))
					.andExpect(status().is3xxRedirection())
					.andExpect(redirectedUrl("/?loginObrigatorio=true"));

			verifyNoInteractions(pessoaJuridicaService);
		}
	}

	@Nested
	@DisplayName("Login web e cadastro com sucesso")
	class LoginECadastroTests {

		@Test
		@DisplayName("Login web cria sessão e cadastro de PF grava os dados do formulário")
		void loginWebECadastroPf() throws Exception {
			Usuario usuario = new Usuario();
			usuario.setId(1L);
			usuario.setNome("Teste");
			usuario.setEmail("teste@teste.com");
			when(usuarioService.autenticar("teste@teste.com", "senha12345")).thenReturn(usuario);

			MvcResult loginResult = mockMvc.perform(post("/login")
					.param("email", "teste@teste.com")
					.param("senha", "senha12345"))
					.andExpect(status().is3xxRedirection())
					.andExpect(redirectedUrl("/principal"))
					.andReturn();

			MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
			assertNotNull(session);
			assertEquals("teste@teste.com", session.getAttribute("usuarioEmail"));

			when(pessoaFisicaService.create(any(PessoaFisica.class)))
					.thenAnswer(invocation -> invocation.getArgument(0));

			mockMvc.perform(post("/cadastroclientepf").session(session)
					.param("nome", "João da Silva")
					.param("endereco", "Rua X, 10")
					.param("cpf", "52998224725")
					.param("profissao", "dev")
					.param("conta.agencia", "0001")
					.param("conta.numero", "123456"))
					.andExpect(status().isOk())
					.andExpect(view().name("sucesso"))
					.andExpect(model().attributeExists("cliente"));

			ArgumentCaptor<PessoaFisica> captor = ArgumentCaptor.forClass(PessoaFisica.class);
			verify(pessoaFisicaService).create(captor.capture());
			PessoaFisica criada = captor.getValue();
			assertEquals("João da Silva", criada.getNome());
			assertEquals("Rua X, 10", criada.getEndereco());
			assertEquals("52998224725", criada.getCpf());
			assertEquals("dev", criada.getProfissao());
			assertEquals("0001", criada.getConta().getAgencia());
			assertEquals("123456", criada.getConta().getNumero());
		}

		@Test
		@DisplayName("Cadastro de PJ com sessão grava os dados do formulário")
		void cadastroPjComSessao() throws Exception {
			when(pessoaJuridicaService.create(any(PessoaJuridica.class)))
					.thenAnswer(invocation -> invocation.getArgument(0));

			mockMvc.perform(post("/cadastroclientepj").session(sessaoAutenticada())
					.param("nome", "Cooperativa Teste")
					.param("endereco", "Av Y, 20")
					.param("cnpj", "11222333000181")
					.param("ramoAtividade", "reciclagem")
					.param("conta.agencia", "0001")
					.param("conta.numero", "654321"))
					.andExpect(status().isOk())
					.andExpect(view().name("sucessopj"))
					.andExpect(model().attributeExists("cliente"));

			ArgumentCaptor<PessoaJuridica> captor = ArgumentCaptor.forClass(PessoaJuridica.class);
			verify(pessoaJuridicaService).create(captor.capture());
			PessoaJuridica criada = captor.getValue();
			assertEquals("Cooperativa Teste", criada.getNome());
			assertEquals("11222333000181", criada.getCnpj());
			assertEquals("reciclagem", criada.getRamoAtividade());
			assertEquals("0001", criada.getConta().getAgencia());
			assertEquals("654321", criada.getConta().getNumero());
		}
	}

	@Nested
	@DisplayName("Erros de cadastro exibidos no formulário")
	class ErroCadastroTests {

		@Test
		@DisplayName("PF com campos obrigatórios ausentes retorna 400 exibindo erro e preservando dados")
		void pfCamposObrigatoriosAusentes() throws Exception {
			when(pessoaFisicaService.create(any(PessoaFisica.class)))
					.thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST,
							"conta.agencia: must not be blank"));

			MvcResult result = mockMvc.perform(post("/cadastroclientepf").session(sessaoAutenticada())
					.param("nome", "João")
					.param("endereco", "Rua X")
					.param("cpf", "52998224725"))
					.andExpect(status().isBadRequest())
					.andExpect(view().name("cadastroclientepf"))
					.andExpect(model().attribute("erro", "conta.agencia: must not be blank"))
					.andReturn();

			PessoaFisica cliente = (PessoaFisica) result.getModelAndView().getModel().get("cliente");
			assertNotNull(cliente);
			assertEquals("João", cliente.getNome());
		}

		@Test
		@DisplayName("PF com CPF inválido retorna 400 exibindo erro")
		void pfCpfInvalido() throws Exception {
			when(pessoaFisicaService.create(any(PessoaFisica.class)))
					.thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "CPF inválido"));

			mockMvc.perform(post("/cadastroclientepf").session(sessaoAutenticada())
					.param("nome", "João")
					.param("endereco", "Rua X")
					.param("cpf", "11111111111")
					.param("conta.agencia", "0001")
					.param("conta.numero", "123456"))
					.andExpect(status().isBadRequest())
					.andExpect(view().name("cadastroclientepf"))
					.andExpect(model().attribute("erro", "CPF inválido"));
		}

		@Test
		@DisplayName("PF com CPF duplicado retorna 409 exibindo erro")
		void pfCpfDuplicado() throws Exception {
			when(pessoaFisicaService.create(any(PessoaFisica.class)))
					.thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "CPF já cadastrado"));

			mockMvc.perform(post("/cadastroclientepf").session(sessaoAutenticada())
					.param("nome", "João")
					.param("endereco", "Rua X")
					.param("cpf", "52998224725")
					.param("conta.agencia", "0001")
					.param("conta.numero", "123456"))
					.andExpect(status().isConflict())
					.andExpect(view().name("cadastroclientepf"))
					.andExpect(model().attribute("erro", "CPF já cadastrado"));
		}

		@Test
		@DisplayName("PF com violação de integridade retorna 409 exibindo CPF já cadastrado")
		void pfViolacaoIntegridade() throws Exception {
			when(pessoaFisicaService.create(any(PessoaFisica.class)))
					.thenThrow(new DataIntegrityViolationException("unique constraint"));

			mockMvc.perform(post("/cadastroclientepf").session(sessaoAutenticada())
					.param("nome", "João")
					.param("endereco", "Rua X")
					.param("cpf", "52998224725")
					.param("conta.agencia", "0001")
					.param("conta.numero", "123456"))
					.andExpect(status().isConflict())
					.andExpect(view().name("cadastroclientepf"))
					.andExpect(model().attribute("erro", "CPF já cadastrado"));
		}

		@Test
		@DisplayName("PJ com CNPJ inválido retorna 400 exibindo erro")
		void pjCnpjInvalido() throws Exception {
			when(pessoaJuridicaService.create(any(PessoaJuridica.class)))
					.thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "CNPJ inválido"));

			mockMvc.perform(post("/cadastroclientepj").session(sessaoAutenticada())
					.param("nome", "Cooperativa")
					.param("endereco", "Av Y")
					.param("cnpj", "11111111111111")
					.param("conta.agencia", "0001")
					.param("conta.numero", "654321"))
					.andExpect(status().isBadRequest())
					.andExpect(view().name("cadastroclientepj"))
					.andExpect(model().attribute("erro", "CNPJ inválido"));
		}

		@Test
		@DisplayName("PJ com CNPJ duplicado retorna 409 exibindo erro")
		void pjCnpjDuplicado() throws Exception {
			when(pessoaJuridicaService.create(any(PessoaJuridica.class)))
					.thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "CNPJ já cadastrado"));

			mockMvc.perform(post("/cadastroclientepj").session(sessaoAutenticada())
					.param("nome", "Cooperativa")
					.param("endereco", "Av Y")
					.param("cnpj", "11222333000181")
					.param("conta.agencia", "0001")
					.param("conta.numero", "654321"))
					.andExpect(status().isConflict())
					.andExpect(view().name("cadastroclientepj"))
					.andExpect(model().attribute("erro", "CNPJ já cadastrado"));
		}

		@Test
		@DisplayName("PJ com violação de integridade retorna 409 exibindo CNPJ já cadastrado")
		void pjViolacaoIntegridade() throws Exception {
			when(pessoaJuridicaService.create(any(PessoaJuridica.class)))
					.thenThrow(new DataIntegrityViolationException("unique constraint"));

			mockMvc.perform(post("/cadastroclientepj").session(sessaoAutenticada())
					.param("nome", "Cooperativa")
					.param("endereco", "Av Y")
					.param("cnpj", "11222333000181")
					.param("conta.agencia", "0001")
					.param("conta.numero", "654321"))
					.andExpect(status().isConflict())
					.andExpect(view().name("cadastroclientepj"))
					.andExpect(model().attribute("erro", "CNPJ já cadastrado"));
		}
	}
}
