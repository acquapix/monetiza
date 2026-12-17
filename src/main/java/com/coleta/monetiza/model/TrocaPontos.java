package com.coleta.monetiza.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tb_troca_pontos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TrocaPontos extends AbstractEntity {

	private static final long serialVersionUID = 1L;

	@ManyToOne(optional = false)
	@JoinColumn(name = "fk_destinador_id", nullable = false)
	@NotNull
	private Destinador destinador;

	@Column(name = "vl_pontos_utilizados", nullable = false, precision = 19, scale = 3)
	@NotNull
	private BigDecimal pontosUtilizados;

	@Column(name = "nr_tokens_gerados", nullable = false)
	@NotNull
	private Integer tokensGerados;

	@Column(name = "dt_data", nullable = false)
	@NotNull
	private LocalDateTime data = LocalDateTime.now();

	public String getDataFormatada() {
		return data == null ? "" : data.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
	}
}
