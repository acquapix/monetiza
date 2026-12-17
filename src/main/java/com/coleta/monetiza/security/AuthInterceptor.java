package com.coleta.monetiza.security;

import java.io.IOException;
import java.util.Optional;
import java.util.Set;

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

	private static final Set<String> PROTECTED_WEB_PATHS = Set.of(
			"/principal",
			"/feed",
			"/perfil",
			"/cadastroclientepf",
			"/cadastroclientepj",
			"/cadastrocolabora",
			"/buscar",
			"/cadastrarcoleta",
			"/agendamentocoleta",
			"/meusagendamentos",
			"/pontuacao",
			"/pontuacao/trocar",
			"/beneficios",
			"/beneficios/resgatar",
			"/subtipos",
			"/coletasdisponiveis",
			"/coletas/concluir",
			"/meuscolaboradores");

	@Autowired
	private JwtService jwtService;

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
			throws IOException {
		if (CorsUtils.isPreFlightRequest(request) || request.getDispatcherType() == DispatcherType.ERROR) {
			return true;
		}

		String path = request.getRequestURI();
		boolean isApi = path.startsWith("/api/");

		if (isApi) {
			if (path.equals("/api/auth/login") || path.equals("/api/auth/register")) {
				return true;
			}
			return autenticarApi(request, response);
		}

		if (!PROTECTED_WEB_PATHS.contains(path)) {
			return true;
		}

		Optional<String> usuarioDaSessao = usuarioDaSessao(request);
		if (usuarioDaSessao.isPresent()) {
			request.setAttribute("usuarioEmail", usuarioDaSessao.get());
			return true;
		}

		response.sendRedirect(request.getContextPath() + "/?loginObrigatorio=true");
		return false;
	}

	private boolean autenticarApi(HttpServletRequest request, HttpServletResponse response) throws IOException {
		Optional<String> usuarioDoToken = extrairBearerToken(request).flatMap(jwtService::validarToken);
		if (usuarioDoToken.isPresent()) {
			request.setAttribute("usuarioEmail", usuarioDoToken.get());
			return true;
		}

		Optional<String> usuarioDaSessao = usuarioDaSessao(request);
		if (usuarioDaSessao.isPresent()) {
			request.setAttribute("usuarioEmail", usuarioDaSessao.get());
			return true;
		}

		response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
		response.setContentType("application/json;charset=UTF-8");
		response.getWriter().write("{\"erro\":\"Não autenticado\"}");
		return false;
	}

	private Optional<String> usuarioDaSessao(HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		if (session == null) {
			return Optional.empty();
		}
		Object email = session.getAttribute("usuarioEmail");
		return email == null ? Optional.empty() : Optional.of(email.toString());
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
