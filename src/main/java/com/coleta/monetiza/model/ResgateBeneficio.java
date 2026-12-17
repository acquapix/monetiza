package com.coleta.monetiza.model;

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
@Table(name = "tb_resgate_beneficio")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResgateBeneficio extends AbstractEntity {

	private static final long serialVersionUID = 1L;

	@ManyToOne(optional = false)
	@JoinColumn(name = "fk_destinador_id", nullable = false)
	@NotNull
	private Destinador destinador;

	@ManyToOne(optional = false)
	@JoinColumn(name = "fk_beneficio_id", nullable = false)
	@NotNull
	private Beneficio beneficio;

	@Column(name = "nr_tokens_utilizados", nullable = false)
	@NotNull
	private Integer tokensUtilizados;

	@Column(name = "dt_data", nullable = false)
	@NotNull
	private LocalDateTime data = LocalDateTime.now();

	public String getDataFormatada() {
		return data == null ? "" : data.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
	}
}
