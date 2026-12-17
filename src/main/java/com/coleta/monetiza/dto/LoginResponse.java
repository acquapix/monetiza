package com.coleta.monetiza.dto;

public record LoginResponse(String token, String tipo, long expiraEmSegundos) {
}
