package com.coleta.monetiza.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.coleta.monetiza.model.Token;
import com.coleta.monetiza.repository.TokenRepository;

@Service
public class TokenService extends AbstractService<Token> {
    private final TokenRepository repository;

    public TokenService(TokenRepository repository) {
        super(repository);
        this.repository = repository;
    }

    public List<Token> listarPorConta(Long contaId) {
        return repository.findByContaId(contaId);
    }
}
