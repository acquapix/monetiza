package com.coleta.monetiza.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.coleta.monetiza.model.Token;
import com.coleta.monetiza.service.TokenService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/token")
@Tag(name = "Tokens", description = "Consulta de tokens de uma conta")
public class TokenController {

	@Autowired
	private TokenService service;

	@GetMapping
	@Operation(summary = "Retorna a lista de tokens")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Resultado com sucesso", content = {
					@Content(mediaType = "application/json") }),
			@ApiResponse(responseCode = "500", description = "Erro interno do servidor", content = {
					@Content(mediaType = "application/json") })
	})
	public ResponseEntity<List<Token>> getAll() {
		return ResponseEntity.ok(service.findAll());
	}

	@GetMapping("/{id}")
	@Operation(summary = "Retorna um token pelo id")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Resultado com sucesso", content = {
					@Content(mediaType = "application/json") }),
			@ApiResponse(responseCode = "404", description = "Token não encontrado", content = {
					@Content(mediaType = "application/json") }),
			@ApiResponse(responseCode = "500", description = "Erro interno do servidor", content = {
					@Content(mediaType = "application/json") })
	})
	public ResponseEntity<Token> get(@PathVariable("id") Long id) {
		return service.findById(id)
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}

	@GetMapping("/conta/{id}")
	@Operation(summary = "Retorna os tokens de uma conta")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Resultado com sucesso", content = {
					@Content(mediaType = "application/json") }),
			@ApiResponse(responseCode = "500", description = "Erro interno do servidor", content = {
					@Content(mediaType = "application/json") })
	})
	public ResponseEntity<List<Token>> getByConta(@PathVariable("id") Long id) {
		return ResponseEntity.ok(service.listarPorConta(id));
	}
}
