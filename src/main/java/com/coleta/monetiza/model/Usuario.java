package com.coleta.monetiza.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tb_usuario")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Usuario extends AbstractEntity {

	private static final long serialVersionUID = 1L;

	@Column(name = "nm_nome", nullable = false, length = 100)
	@NotBlank
	private String nome;

	@Column(name = "ds_email", nullable = false, unique = true, length = 150)
	@NotBlank
	@Email
	private String email;

	@Column(name = "ds_senha", nullable = false, length = 100)
	@NotBlank
	@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
	private String senha;
}
