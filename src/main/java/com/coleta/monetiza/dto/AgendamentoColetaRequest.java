package com.coleta.monetiza.dto;

import com.coleta.monetiza.model.LocalColeta;
import com.coleta.monetiza.model.TipoColeta;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AgendamentoColetaRequest {

	@NotNull(message = "A categoria é obrigatória")
	private TipoColeta categoria;

	@NotNull(message = "O subtipo é obrigatório")
	private Long subtipoId;

	@NotBlank(message = "A data e hora são obrigatórias")
	private String dataHora;

	@NotNull(message = "O local é obrigatório")
	private LocalColeta local;

	@Size(max = 160, message = "O endereço de entrega deve ter no máximo 160 caracteres")
	private String enderecoEntrega;

	@NotNull(message = "A cooperativa é obrigatória")
	private Long cooperativaId;
}
