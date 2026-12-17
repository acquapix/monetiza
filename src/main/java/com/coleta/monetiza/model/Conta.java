package com.coleta.monetiza.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tb_conta")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Conta extends AbstractEntity {

	private static final long serialVersionUID = 1L;

	@Column(name = "nr_agencia", nullable = false)
	@NotBlank
	private String agencia;

	@Column(name = "nm_numero", nullable = false, length = 10)
	@NotBlank
	private String numero;

	@Column(name = "vl_saldo", nullable = false, precision = 19, scale = 2)
	@NotNull
	@DecimalMin("0.00")
	private BigDecimal saldo = BigDecimal.ZERO;

}
