package com.coleta.monetiza.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tb_subtipo_residuo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubtipoResiduo extends AbstractEntity {

	private static final long serialVersionUID = 1L;

	@Column(name = "nm_nome", nullable = false, length = 60)
	@NotBlank
	private String nome;

	@Enumerated(EnumType.STRING)
	@Column(name = "nm_categoria", nullable = false, length = 30)
	@NotNull
	private TipoColeta categoria;

	@Column(name = "fl_personalizado", nullable = false)
	private boolean personalizado;

	@Column(name = "fl_ativo", nullable = false)
	private boolean ativo = true;

	@ManyToOne
	@JoinColumn(name = "fk_criado_por_id")
	private Destinador criadoPor;
}
