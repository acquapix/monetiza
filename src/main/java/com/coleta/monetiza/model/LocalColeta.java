package com.coleta.monetiza.model;

public enum LocalColeta {

	ENDERECO_DESTINADOR("Endereço do destinador"),
	PONTO_ENTREGA("Ponto de entrega no beneficiário");

	private final String descricao;

	LocalColeta(String descricao) {
		this.descricao = descricao;
	}

	public String getDescricao() {
		return descricao;
	}
}
