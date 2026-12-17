package com.coleta.monetiza.service;

import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

@Service
public class ValidacaoService {

	private final Validator validator;

	public ValidacaoService(Validator validator) {
		this.validator = validator;
	}

	public void validar(Object alvo) {
		if (alvo == null) {
			return;
		}

		Set<ConstraintViolation<Object>> violacoes = validator.validate(alvo);
		if (!violacoes.isEmpty()) {
			String mensagem = violacoes.stream()
					.map(violacao -> violacao.getPropertyPath() + ": " + violacao.getMessage())
					.sorted()
					.collect(Collectors.joining("; "));
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
		}
	}
}
