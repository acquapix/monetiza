package com.coleta.monetiza.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tb_beneficio")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Beneficio extends AbstractEntity {

	private static final long serialVersionUID = 1L;

	@Column(name = "nm_nome", nullable = false, length = 80)
	@NotBlank
	private String nome;

	@Column(name = "ds_descricao", length = 255)
	private String descricao;

	@Column(name = "nr_custo_tokens", nullable = false)
	@NotNull
	@Positive
	private Integer custoTokens;

	@Column(name = "fl_ativo", nullable = false)
	private boolean ativo = true;
}
