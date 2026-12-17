package com.coleta.monetiza.model;

public enum StatusColeta {

	AGENDADA("Agendada"),
	CONCLUIDA("Concluída"),
	CANCELADA("Cancelada");

	private final String descricao;

	StatusColeta(String descricao) {
		this.descricao = descricao;
	}

	public String getDescricao() {
		return descricao;
	}
}
