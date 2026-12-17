package com.coleta.monetiza.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tb_destinador")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Destinador extends AbstractEntity {

	private static final long serialVersionUID = 1L;

	@OneToOne(optional = false)
	@JoinColumn(name = "fk_usuario_id", nullable = false, unique = true)
	@NotNull
	private Usuario usuario;

	@Column(name = "cd_cpf", nullable = false, unique = true, length = 11)
	@NotBlank
	private String cpf;

	@Column(name = "ds_rua", nullable = false, length = 120)
	@NotBlank
	private String rua;

	@Column(name = "nr_numero", nullable = false, length = 10)
	@NotBlank
	private String numero;

	@Column(name = "ds_bairro", nullable = false, length = 60)
	@NotBlank
	private String bairro;

	@Column(name = "ds_cidade", nullable = false, length = 60)
	@NotBlank
	private String cidade;

	@Column(name = "sg_estado", nullable = false, length = 2)
	@NotBlank
	private String estado;

	@Column(name = "cd_cep", nullable = false, length = 9)
	@NotBlank
	private String cep;

	@Column(name = "vl_pontos", nullable = false, precision = 19, scale = 3)
	private BigDecimal pontos = BigDecimal.ZERO;

	@Column(name = "nr_tokens", nullable = false)
	private Integer tokens = 0;

	public String getEnderecoCompleto() {
		return rua + ", " + numero + " - " + bairro + ", " + cidade + "/" + estado + " - CEP " + cep;
	}
}
