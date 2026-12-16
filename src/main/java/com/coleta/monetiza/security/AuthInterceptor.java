package com.coleta.monetiza.security;

import java.io.IOException;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.cors.CorsUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import com.coleta.monetiza.service.JwtService;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Component
public class AuthInterceptor implements HandlerInterceptor {

	@Autowired
	private JwtService jwtService;

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
			throws IOException {
		if (CorsUtils.isPreFlightRequest(request) || request.getDispatcherType() == DispatcherType.ERROR) {
			return true;
		}

		String path = request.getRequestURI();
		String method = request.getMethod();
		boolean isApi = path.startsWith("/api/");

		if (path.equals("/api/auth/login") || path.equals("/api/auth/register")) {
			return true;
		}

		if (!isApi && ("GET".equalsIgnoreCase(method) || "HEAD".equalsIgnoreCase(method)
				|| "OPTIONS".equalsIgnoreCase(method))) {
			return true;
		}

		if (path.equals("/login") && "POST".equalsIgnoreCase(method)) {
			return true;
		}

		Optional<String> usuarioDoToken = extrairBearerToken(request).flatMap(jwtService::validarToken);
		if (usuarioDoToken.isPresent()) {
			request.setAttribute("usuarioEmail", usuarioDoToken.get());
			return true;
		}

		HttpSession session = request.getSession(false);
		if (session != null && session.getAttribute("usuarioEmail") != null) {
			request.setAttribute("usuarioEmail", session.getAttribute("usuarioEmail"));
			return true;
		}

		if (isApi) {
			response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
			response.setContentType("application/json;charset=UTF-8");
			response.getWriter().write("{\"erro\":\"Não autenticado\"}");
		} else {
			response.sendRedirect("/");
		}
		return false;
	}

	private Optional<String> extrairBearerToken(HttpServletRequest request) {
		String header = request.getHeader("Authorization");
		if (header == null || !header.startsWith("Bearer ")) {
			return Optional.empty();
		}
		String token = header.substring("Bearer ".length()).trim();
		return token.isEmpty() ? Optional.empty() : Optional.of(token);
	}
}
