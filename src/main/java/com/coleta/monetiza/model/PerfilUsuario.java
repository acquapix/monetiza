package com.coleta.monetiza.model;

public enum PerfilUsuario {

	ADMIN("Administrador"),
	DESTINADOR("Destinador de resíduos"),
	COLABORADOR("Colaborador de cooperativa"),
	COOPERADO("Cooperado (cooperativa)");

	private final String descricao;

	PerfilUsuario(String descricao) {
		this.descricao = descricao;
	}

	public String getDescricao() {
		return descricao;
	}
}
