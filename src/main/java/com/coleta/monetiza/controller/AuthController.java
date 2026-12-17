package com.coleta.monetiza.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.coleta.monetiza.dto.LoginRequest;
import com.coleta.monetiza.dto.LoginResponse;
import com.coleta.monetiza.dto.RegisterRequest;
import com.coleta.monetiza.model.Usuario;
import com.coleta.monetiza.service.JwtService;
import com.coleta.monetiza.service.UsuarioService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticação", description = "Cadastro e login de usuários")
public class AuthController {

	@Autowired
	private UsuarioService usuarioService;

	@Autowired
	private JwtService jwtService;

	@PostMapping("/register")
	@Operation(summary = "Cadastra um usuário")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "201", description = "Usuário cadastrado com sucesso", content = {
					@Content(mediaType = "application/json") }),
			@ApiResponse(responseCode = "400", description = "Dados inválidos", content = {
					@Content(mediaType = "application/json") }),
			@ApiResponse(responseCode = "409", description = "E-mail já cadastrado", content = {
					@Content(mediaType = "application/json") }),
			@ApiResponse(responseCode = "500", description = "Erro interno do servidor", content = {
					@Content(mediaType = "application/json") })
	})
	public ResponseEntity<Usuario> register(@Valid @RequestBody RegisterRequest request) {
		Usuario usuario = usuarioService.registrar(request.nome(), request.email(), request.senha());
		return ResponseEntity.status(HttpStatus.CREATED).body(usuario);
	}

	@PostMapping("/login")
	@Operation(summary = "Autentica um usuário e retorna um token JWT")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Autenticado com sucesso", content = {
					@Content(mediaType = "application/json") }),
			@ApiResponse(responseCode = "400", description = "Dados inválidos", content = {
					@Content(mediaType = "application/json") }),
			@ApiResponse(responseCode = "401", description = "Credenciais inválidas", content = {
					@Content(mediaType = "application/json") }),
			@ApiResponse(responseCode = "500", description = "Erro interno do servidor", content = {
					@Content(mediaType = "application/json") })
	})
	public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
		Usuario usuario = usuarioService.autenticar(request.email(), request.senha());
		String token = jwtService.gerarToken(usuario.getEmail());
		return ResponseEntity.ok(new LoginResponse(token, "Bearer", jwtService.getExpiracaoSegundos()));
	}
}
