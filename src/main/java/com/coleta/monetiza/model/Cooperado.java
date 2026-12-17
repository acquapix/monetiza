package com.coleta.monetiza.model;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tb_cooperado")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Cooperado extends AbstractEntity {

	private static final long serialVersionUID = 1L;

	@OneToOne(optional = false)
	@JoinColumn(name = "fk_usuario_id", nullable = false, unique = true)
	@NotNull
	private Usuario usuario;

	@OneToOne(optional = false)
	@JoinColumn(name = "fk_cooperativa_id", nullable = false, unique = true)
	@NotNull
	private PessoaJuridica cooperativa;
}
