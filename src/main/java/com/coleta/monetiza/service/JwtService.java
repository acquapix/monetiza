package com.coleta.monetiza.service;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Optional;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

	private final SecretKey key;
	private final long expirationSeconds;

	public JwtService(@Value("${api.security.token.secret}") String secret,
			@Value("${api.security.token.expiration-minutes:60}") long expirationMinutes) {
		byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
		if (keyBytes.length < 32) {
			throw new IllegalStateException("api.security.token.secret deve ter ao menos 32 bytes");
		}
		this.key = Keys.hmacShaKeyFor(keyBytes);
		this.expirationSeconds = expirationMinutes * 60L;
	}

	public String gerarToken(String email) {
		Date agora = new Date();
		Date expiracao = new Date(agora.getTime() + expirationSeconds * 1000L);

		return Jwts.builder()
				.setSubject(email)
				.setIssuedAt(agora)
				.setExpiration(expiracao)
				.signWith(key, SignatureAlgorithm.HS256)
				.compact();
	}

	public Optional<String> validarToken(String token) {
		try {
			Claims claims = Jwts.parserBuilder()
					.setSigningKey(key)
					.build()
					.parseClaimsJws(token)
					.getBody();
			return Optional.ofNullable(claims.getSubject());
		} catch (JwtException | IllegalArgumentException ex) {
			return Optional.empty();
		}
	}

	public long getExpiracaoSegundos() {
		return expirationSeconds;
	}
}
