package com.coleta.monetiza.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.coleta.monetiza.dto.DestinadorCadastroRequest;
import com.coleta.monetiza.model.Destinador;
import com.coleta.monetiza.model.PerfilUsuario;
import com.coleta.monetiza.model.TrocaPontos;
import com.coleta.monetiza.model.Usuario;
import com.coleta.monetiza.repository.DestinadorRepository;
import com.coleta.monetiza.repository.TrocaPontosRepository;

@Service
public class DestinadorService extends AbstractService<Destinador> {

	public static final BigDecimal KG_POR_PONTO = BigDecimal.ONE;
	public static final BigDecimal PONTOS_POR_TOKEN = BigDecimal.TEN;

	private final DestinadorRepository repository;
	private final TrocaPontosRepository trocaPontosRepository;
	private final UsuarioService usuarioService;
	private final ValidacaoService validacaoService;

	public DestinadorService(DestinadorRepository repository, TrocaPontosRepository trocaPontosRepository,
			UsuarioService usuarioService, ValidacaoService validacaoService) {
		super(repository);
		this.repository = repository;
		this.trocaPontosRepository = trocaPontosRepository;
		this.usuarioService = usuarioService;
		this.validacaoService = validacaoService;
	}

	@Transactional
	public Destinador registrar(DestinadorCadastroRequest request) {
		validarSenhas(request.getSenha(), request.getConfirmacaoSenha());
		validacaoService.validar(request);

		String cpf = DocumentoValidator.normalizarCpf(request.getCpf());
		if (cpf == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CPF inválido");
		}
		if (repository.existsByCpf(cpf)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "CPF já cadastrado");
		}

		Usuario usuario = usuarioService.registrar(request.getNome(), request.getEmail(), request.getSenha(),
				PerfilUsuario.DESTINADOR);

		Destinador destinador = new Destinador();
		destinador.setUsuario(usuario);
		destinador.setCpf(cpf);
		destinador.setRua(request.getRua().trim());
		destinador.setNumero(request.getNumero().trim());
		destinador.setBairro(request.getBairro().trim());
		destinador.setCidade(request.getCidade().trim());
		destinador.setEstado(request.getEstado().trim().toUpperCase());
		destinador.setCep(request.getCep().trim());
		destinador.setPontos(BigDecimal.ZERO);
		destinador.setTokens(0);
		return repository.save(destinador);
	}

	public Optional<Destinador> buscarPorUsuarioEmail(String email) {
		if (email == null || email.isBlank()) {
			return Optional.empty();
		}
		return repository.findByUsuario_EmailIgnoreCase(email.trim());
	}

	@Transactional
	public void adicionarPontos(Destinador destinador, BigDecimal quilos) {
		if (quilos == null || quilos.signum() <= 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O peso coletado deve ser maior que zero");
		}
		Destinador gerenciado = carregar(destinador);
		BigDecimal pontosAtuais = gerenciado.getPontos() != null ? gerenciado.getPontos() : BigDecimal.ZERO;
		gerenciado.setPontos(pontosAtuais.add(quilos));
		repository.save(gerenciado);
	}

	@Transactional
	public TrocaPontos converterPontosEmTokens(Destinador destinador) {
		Destinador gerenciado = carregar(destinador);
		BigDecimal pontos = gerenciado.getPontos() != null ? gerenciado.getPontos() : BigDecimal.ZERO;
		int tokensGerados = pontos.divideToIntegralValue(PONTOS_POR_TOKEN).intValue();

		if (tokensGerados <= 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"É necessário acumular ao menos 10 pontos (10 kg) para trocar por 1 token");
		}

		BigDecimal pontosUtilizados = PONTOS_POR_TOKEN.multiply(BigDecimal.valueOf(tokensGerados));
		gerenciado.setPontos(pontos.subtract(pontosUtilizados));
		gerenciado.setTokens((gerenciado.getTokens() != null ? gerenciado.getTokens() : 0) + tokensGerados);
		repository.save(gerenciado);

		TrocaPontos troca = new TrocaPontos(gerenciado, pontosUtilizados, tokensGerados, LocalDateTime.now());
		return trocaPontosRepository.save(troca);
	}

	@Transactional
	public void debitarTokens(Destinador destinador, int quantidade) {
		if (quantidade <= 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A quantidade de tokens deve ser maior que zero");
		}
		Destinador gerenciado = carregar(destinador);
		int tokensAtuais = gerenciado.getTokens() != null ? gerenciado.getTokens() : 0;
		if (tokensAtuais < quantidade) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tokens insuficientes para este benefício");
		}
		gerenciado.setTokens(tokensAtuais - quantidade);
		repository.save(gerenciado);
	}

	public List<TrocaPontos> listarTrocas(Long destinadorId) {
		return trocaPontosRepository.findByDestinadorIdOrderByDataDesc(destinadorId);
	}

	private Destinador carregar(Destinador destinador) {
		if (destinador == null || destinador.getId() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Destinador inválido");
		}
		return repository.findById(destinador.getId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Destinador não encontrado"));
	}

	private void validarSenhas(String senha, String confirmacaoSenha) {
		if (senha == null || !senha.equals(confirmacaoSenha)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "As senhas não conferem");
		}
	}
}
