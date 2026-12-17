package com.coleta.monetiza.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tb_agendamento_coleta")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AgendamentoColeta extends AbstractEntity {

	private static final long serialVersionUID = 1L;

	@ManyToOne(optional = false)
	@JoinColumn(name = "fk_destinador_id", nullable = false)
	@NotNull
	private Destinador destinador;

	@Enumerated(EnumType.STRING)
	@Column(name = "nm_categoria", nullable = false, length = 30)
	@NotNull
	private TipoColeta categoria;

	@ManyToOne(optional = false)
	@JoinColumn(name = "fk_subtipo_id", nullable = false)
	@NotNull
	private SubtipoResiduo subtipo;

	@Column(name = "dt_data_hora", nullable = false)
	@NotNull
	private LocalDateTime dataHora;

	@Enumerated(EnumType.STRING)
	@Column(name = "tp_local", nullable = false, length = 30)
	@NotNull
	private LocalColeta local;

	@Column(name = "ds_endereco_entrega", length = 160)
	private String enderecoEntrega;

	@Enumerated(EnumType.STRING)
	@Column(name = "tp_status", nullable = false, length = 20)
	@NotNull
	private StatusColeta status = StatusColeta.AGENDADA;

	@ManyToOne(optional = false)
	@JoinColumn(name = "fk_cooperativa_id", nullable = false)
	@NotNull
	private PessoaJuridica cooperativa;

	@Column(name = "vl_peso_kg", precision = 19, scale = 3)
	private BigDecimal pesoKg;

	@Column(name = "vl_pontos_gerados", precision = 19, scale = 3)
	private BigDecimal pontosGerados;

	@ManyToOne
	@JoinColumn(name = "fk_coletado_por_id")
	private Colaborador coletadoPor;

	@Column(name = "dt_conclusao")
	private LocalDateTime dataConclusao;

	public String getDataHoraFormatada() {
		return dataHora == null ? "" : dataHora.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
	}

	public String getDataConclusaoFormatada() {
		return dataConclusao == null ? "" : dataConclusao.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
	}
}
