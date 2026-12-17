package com.coleta.monetiza.model;

import java.math.BigDecimal;
import java.util.Calendar;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Table(name = "tb_movimentacao")
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Movimentacao extends AbstractEntity {

	private static final long serialVersionUID = 1L;

	@Column(name = "vl_valor", nullable = false, precision = 19, scale = 2)
	@NotNull
	@Positive
	private BigDecimal valor;

	@Enumerated(EnumType.STRING)
	@Column(name = "nm_tipo_movimentacao", nullable = false)
	@NotNull(message = "O tipo de movimentação é obrigatório")
	private TipoMovimentacao tipo;

	@Enumerated(EnumType.STRING)
	@Column(name = "nm_tipo_coleta", nullable = false)
	@NotNull(message = "O tipo de coleta é obrigatório")
	private TipoColeta tipoColeta;

	@ManyToOne(cascade = { CascadeType.MERGE })
	@JoinColumn(name = "fk_conta_id", nullable = false)
	@NotNull(message = "A conta da movimentação é obrigatória")
	private Conta conta;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "dt_data")
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm")
	private Calendar data;

}