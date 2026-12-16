package com.coleta.monetiza.service;

public final class DocumentoValidator {

	private DocumentoValidator() {
	}

	public static String normalizarCpf(String cpf) {
		if (cpf == null) {
			return null;
		}
		String valor = cpf.trim();
		if (!valor.matches("\\d{11}") && !valor.matches("\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}")) {
			return null;
		}
		String digitos = valor.replaceAll("\\D", "");
		return isCpfValido(digitos) ? digitos : null;
	}

	public static String normalizarCnpj(String cnpj) {
		if (cnpj == null) {
			return null;
		}
		String valor = cnpj.trim();
		if (!valor.matches("\\d{14}") && !valor.matches("\\d{2}\\.\\d{3}\\.\\d{3}/\\d{4}-\\d{2}")) {
			return null;
		}
		String digitos = valor.replaceAll("\\D", "");
		return isCnpjValido(digitos) ? digitos : null;
	}

	private static boolean isCpfValido(String cpf) {
		if (cpf.chars().distinct().count() == 1) {
			return false;
		}

		int soma = 0;
		for (int i = 0; i < 9; i++) {
			soma += Character.getNumericValue(cpf.charAt(i)) * (10 - i);
		}
		int primeiroDigito = (soma * 10) % 11;
		if (primeiroDigito == 10) {
			primeiroDigito = 0;
		}
		if (primeiroDigito != Character.getNumericValue(cpf.charAt(9))) {
			return false;
		}

		soma = 0;
		for (int i = 0; i < 10; i++) {
			soma += Character.getNumericValue(cpf.charAt(i)) * (11 - i);
		}
		int segundoDigito = (soma * 10) % 11;
		if (segundoDigito == 10) {
			segundoDigito = 0;
		}
		return segundoDigito == Character.getNumericValue(cpf.charAt(10));
	}

	private static boolean isCnpjValido(String cnpj) {
		if (cnpj.chars().distinct().count() == 1) {
			return false;
		}

		int[] pesosPrimeiroDigito = { 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2 };
		int soma = 0;
		for (int i = 0; i < pesosPrimeiroDigito.length; i++) {
			soma += Character.getNumericValue(cnpj.charAt(i)) * pesosPrimeiroDigito[i];
		}
		int resto = soma % 11;
		int primeiroDigito = resto < 2 ? 0 : 11 - resto;
		if (primeiroDigito != Character.getNumericValue(cnpj.charAt(12))) {
			return false;
		}

		int[] pesosSegundoDigito = { 6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2 };
		soma = 0;
		for (int i = 0; i < pesosSegundoDigito.length; i++) {
			soma += Character.getNumericValue(cnpj.charAt(i)) * pesosSegundoDigito[i];
		}
		resto = soma % 11;
		int segundoDigito = resto < 2 ? 0 : 11 - resto;
		return segundoDigito == Character.getNumericValue(cnpj.charAt(13));
	}
}
