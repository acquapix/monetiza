package com.coleta.monetiza.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CooperadoCadastroRequest {

	@NotBlank(message = "O nome da cooperativa é obrigatório")
	@Size(max = 60, message = "O nome da cooperativa deve ter no máximo 60 caracteres")
	private String nomeCooperativa;

	@NotBlank(message = "O e-mail é obrigatório")
	@Email(message = "E-mail inválido")
	@Size(max = 150, message = "O e-mail deve ter no máximo 150 caracteres")
	private String email;

	@NotBlank(message = "A senha é obrigatória")
	@Size(min = 8, max = 100, message = "A senha deve ter entre 8 e 100 caracteres")
	private String senha;

	@NotBlank(message = "A confirmação de senha é obrigatória")
	private String confirmacaoSenha;

	@NotBlank(message = "O CNPJ é obrigatório")
	private String cnpj;

	@NotBlank(message = "A rua é obrigatória")
	@Size(max = 120, message = "A rua deve ter no máximo 120 caracteres")
	private String rua;

	@NotBlank(message = "O número é obrigatório")
	@Size(max = 10, message = "O número deve ter no máximo 10 caracteres")
	private String numero;

	@NotBlank(message = "O bairro é obrigatório")
	@Size(max = 60, message = "O bairro deve ter no máximo 60 caracteres")
	private String bairro;

	@NotBlank(message = "A cidade é obrigatória")
	@Size(max = 60, message = "A cidade deve ter no máximo 60 caracteres")
	private String cidade;

	@NotBlank(message = "O estado é obrigatório")
	@Size(min = 2, max = 2, message = "O estado deve ter 2 letras")
	private String estado;

	@NotBlank(message = "O CEP é obrigatório")
	@Pattern(regexp = "\\d{5}-?\\d{3}", message = "CEP inválido")
	private String cep;
}
