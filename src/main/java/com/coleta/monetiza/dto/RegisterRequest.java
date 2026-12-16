package com.coleta.monetiza.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
		@NotBlank(message = "O nome é obrigatório") String nome,
		@NotBlank(message = "O e-mail é obrigatório") @Email(message = "E-mail inválido") String email,
		@NotBlank(message = "A senha é obrigatória") @Size(min = 8, message = "A senha deve ter ao menos 8 caracteres") String senha) {
}
