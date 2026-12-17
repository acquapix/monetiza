package com.coleta.monetiza.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tb_colaborador")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Colaborador extends AbstractEntity {

	private static final long serialVersionUID = 1L;

	@OneToOne(optional = false)
	@JoinColumn(name = "fk_usuario_id", nullable = false, unique = true)
	@NotNull
	private Usuario usuario;

	@Column(name = "cd_cpf", nullable = false, unique = true, length = 11)
	@NotBlank
	private String cpf;

	@ManyToOne(optional = false)
	@JoinColumn(name = "fk_cooperativa_id", nullable = false)
	@NotNull
	private PessoaJuridica cooperativa;
}
