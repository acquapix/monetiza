package com.coleta.monetiza.service;

public final class EnderecoUtil {

	private EnderecoUtil() {
	}

	public static String formatar(String rua, String numero, String bairro, String cidade, String estado, String cep) {
		String endereco = String.format("%s, %s - %s, %s/%s - CEP %s",
				valor(rua), valor(numero), valor(bairro), valor(cidade), valor(estado), valor(cep));
		if (endereco.length() > 120) {
			throw new IllegalArgumentException("Endereço muito longo; reduza os campos de endereço");
		}
		return endereco;
	}

	private static String valor(String texto) {
		return texto == null ? "" : texto.trim();
	}
}
