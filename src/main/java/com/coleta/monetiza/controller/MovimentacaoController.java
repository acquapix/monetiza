package com.coleta.monetiza.controller;

import java.net.URI;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.coleta.monetiza.model.Movimentacao;
import com.coleta.monetiza.service.MovimentacaoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/movimentacao")
@Tag(name = "Movimentações", description = "Movimentações financeiras de uma conta corrente")
public class MovimentacaoController implements IController<Movimentacao> {

	@Autowired
	private MovimentacaoService service;

	@Override
	@GetMapping(produces = "application/json")
	@Operation(summary = "Retorna a lista de movimentações", description = "Obtém uma lista de movimentações com todos os seus dados")
	public ResponseEntity<List<Movimentacao>> getAll() {
		return ResponseEntity.ok(service.findAll());
	}

	@Override
	@Operation(summary = "Retorna a lista de movimentações, de forma paginada", description = "Obtém uma lista de movimentações com todos os seus dados, de forma paginada")
	@GetMapping(value = "/page", produces = "application/json")
	public ResponseEntity<Page<Movimentacao>> getAll(Pageable pageable) {
		return ResponseEntity.ok(service.findAll(pageable));
	}

	@Override
	@GetMapping(value = "/{id}", produces = "application/json")
	@Operation(summary = "Retorna uma movimentação pelo ID", description = "Obtém os dados de uma movimentação específica")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Resultado com sucesso", content = {
					@Content(mediaType = "application/json") }),
			@ApiResponse(responseCode = "404", description = "Movimentação não encontrada", content = {
					@Content(mediaType = "application/json") }),
			@ApiResponse(responseCode = "500", description = "Erro interno do servidor", content = {
					@Content(mediaType = "application/json") })
	})
	public ResponseEntity<Movimentacao> get(@PathVariable("id") Long id) {
		Optional<Movimentacao> movimentacao = service.findById(id);
		if (movimentacao.isPresent()) {
			return ResponseEntity.ok(movimentacao.get());
		}
		return ResponseEntity.notFound().build();
	}

	@GetMapping(value = "/conta/{id}", produces = "application/json")
	@Operation(summary = "Retorna as movimentações de uma conta", description = "Obtém todas as movimentações vinculadas a uma conta corrente")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Resultado com sucesso", content = {
					@Content(mediaType = "application/json") }),
			@ApiResponse(responseCode = "500", description = "Erro interno do servidor", content = {
					@Content(mediaType = "application/json") })
	})
	public ResponseEntity<List<Movimentacao>> listarMovimentacaoDaConta(@PathVariable("id") Long id) {
		return ResponseEntity.ok(service.listarMovimentacaoByContaId(id));
	}

	@Override
	@PostMapping(produces = "application/json")
	@Operation(summary = "Cria uma movimentação", description = "Registra uma movimentação financeira e atualiza o saldo e os tokens da conta")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "201", description = "Movimentação criada com sucesso", content = {
					@Content(mediaType = "application/json") }),
			@ApiResponse(responseCode = "400", description = "Dados inválidos ou saldo insuficiente", content = {
					@Content(mediaType = "application/json") }),
			@ApiResponse(responseCode = "404", description = "Conta não encontrada", content = {
					@Content(mediaType = "application/json") }),
			@ApiResponse(responseCode = "500", description = "Erro interno do servidor", content = {
					@Content(mediaType = "application/json") })
	})
	public ResponseEntity<Movimentacao> post(@Valid @RequestBody Movimentacao movimentacao) {
		Optional<Movimentacao> movimentacaoCriada = service.registrar(movimentacao);

		if (movimentacaoCriada.isPresent()) {
			Movimentacao movimentacaoPersistida = movimentacaoCriada.get();
			URI location = ServletUriComponentsBuilder
					.fromCurrentRequest()
					.path("/{id}")
					.buildAndExpand(movimentacaoPersistida.getId())
					.toUri();
			return ResponseEntity.created(location).body(movimentacaoPersistida);
		}

		return ResponseEntity.notFound().build();
	}

	@Override
	@DeleteMapping(value = "/{id}")
	@Operation(summary = "Exclui uma movimentação", description = "Exclui uma movimentação e estorna o impacto dela no saldo e nos tokens da conta")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "204", description = "Movimentação excluída com sucesso"),
			@ApiResponse(responseCode = "404", description = "Movimentação não encontrada", content = {
					@Content(mediaType = "application/json") }),
			@ApiResponse(responseCode = "409", description = "Estorno não permitido (saldo insuficiente)", content = {
					@Content(mediaType = "application/json") }),
			@ApiResponse(responseCode = "500", description = "Erro interno do servidor", content = {
					@Content(mediaType = "application/json") })
	})
	public ResponseEntity<Movimentacao> delete(@PathVariable("id") Long id) {
		if (service.delete(id)) {
			return ResponseEntity.noContent().build();
		}
		return ResponseEntity.notFound().build();
	}
}
