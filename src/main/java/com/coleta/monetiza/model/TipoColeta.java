package com.coleta.monetiza.model;

public enum TipoColeta {

	SECO("Seco"),
	UMIDO("Úmido"),
	ELETROELETRONICO("Eletrônico");

	private final String descricao;

	TipoColeta(String descricao) {
		this.descricao = descricao;
	}

	public String getDescricao() {
		return descricao;
	}
}
