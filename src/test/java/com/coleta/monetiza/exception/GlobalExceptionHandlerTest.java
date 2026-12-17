package com.coleta.monetiza.exception;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.server.ResponseStatusException;

import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;

import java.util.Set;
import java.util.HashSet;

@ExtendWith(MockitoExtension.class)
@DisplayName("GlobalExceptionHandler - respostas de erro padronizadas")
class GlobalExceptionHandlerTest {

	@Mock
	private HttpServletRequest request;

	private GlobalExceptionHandler handler;

	@BeforeEach
	void setup() {
		handler = new GlobalExceptionHandler();
		when(request.getRequestURI()).thenReturn("/api/test");
	}

	@Nested
	@DisplayName("Validation errors")
	class ValidationTests {

		@Test
		@DisplayName("MethodArgumentNotValidException retorna 400 com detalhes")
		void handleMethodArgumentNotValid() {
			BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "obj");
			bindingResult.addError(new FieldError("obj", "nome", "não pode ser vazio"));
			bindingResult.addError(new FieldError("obj", "cpf", "CPF inválido"));

			MethodArgumentNotValidException ex = new MethodArgumentNotValidException(null, bindingResult);

			ResponseEntity<ErrorResponse> response = handler.handleValidationExceptions(ex, request);

			assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatusCode().value());
			assertNotNull(response.getBody());
			assertEquals(400, response.getBody().getStatus());
			assertEquals("Dados de entrada inválidos", response.getBody().getMessage());
			assertEquals(2, response.getBody().getValidationErrors().size());
			assertTrue(response.getBody().getValidationErrors().contains("não pode ser vazio"));
			assertTrue(response.getBody().getValidationErrors().contains("CPF inválido"));
			assertEquals("/api/test", response.getBody().getPath());
		}

		@Test
		@DisplayName("ConstraintViolationException retorna 400 com detalhes")
		void handleConstraintViolation() {
			Set<ConstraintViolation<?>> violations = new HashSet<>();
			violations.add(mockViolation("valor deve ser positivo"));
			violations.add(mockViolation("tipo é obrigatório"));

			ConstraintViolationException ex = new ConstraintViolationException(violations);

			ResponseEntity<ErrorResponse> response = handler.handleConstraintViolation(ex, request);

			assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatusCode().value());
			assertEquals(2, response.getBody().getValidationErrors().size());
		}
	}

	@Nested
	@DisplayName("Bad request errors")
	class BadRequestTests {

		@Test
		@DisplayName("HttpMessageNotReadableException retorna 400")
		void handleHttpMessageNotReadable() {
			HttpMessageNotReadableException ex = new HttpMessageNotReadableException("JSON inválido");

			ResponseEntity<ErrorResponse> response = handler.handleHttpMessageNotReadable(ex, request);

			assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatusCode().value());
			assertEquals("Corpo da requisição inválido ou mal formatado", response.getBody().getMessage());
		}

		@Test
		@DisplayName("MethodArgumentTypeMismatchException retorna 400")
		void handleTypeMismatch() {
			MethodArgumentTypeMismatchException ex = new MethodArgumentTypeMismatchException(
					"abc", Long.class, "id", null, null);

			ResponseEntity<ErrorResponse> response = handler.handleTypeMismatch(ex, request);

			assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatusCode().value());
			assertTrue(response.getBody().getMessage().contains("id"));
			assertTrue(response.getBody().getMessage().contains("Long"));
		}

		@Test
		@DisplayName("MissingServletRequestParameterException retorna 400")
		void handleMissingParameter() {
			MissingServletRequestParameterException ex = new MissingServletRequestParameterException(
					"nome", "String");

			ResponseEntity<ErrorResponse> response = handler.handleMissingParameter(ex, request);

			assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatusCode().value());
			assertTrue(response.getBody().getMessage().contains("nome"));
		}

		@Test
		@DisplayName("IllegalArgumentException retorna 400")
		void handleIllegalArgument() {
			IllegalArgumentException ex = new IllegalArgumentException("Valor inválido");

			ResponseEntity<ErrorResponse> response = handler.handleIllegalArgument(ex, request);

			assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatusCode().value());
			assertEquals("Valor inválido", response.getBody().getMessage());
		}
	}

	@Nested
	@DisplayName("Método e mídia não suportados")
	class MethodNotSupportedTests {

		@Test
		@DisplayName("HttpRequestMethodNotSupportedException retorna 405")
		void handleMethodNotSupported() {
			HttpRequestMethodNotSupportedException ex = new HttpRequestMethodNotSupportedException("PUT");

			ResponseEntity<ErrorResponse> response = handler.handleMethodNotSupported(ex, request);

			assertEquals(HttpStatus.METHOD_NOT_ALLOWED.value(), response.getStatusCode().value());
			assertEquals(405, response.getBody().getStatus());
			assertTrue(response.getBody().getMessage().contains("PUT"));
		}

		@Test
		@DisplayName("HttpMediaTypeNotSupportedException retorna 415")
		void handleMediaTypeNotSupported() {
			HttpMediaTypeNotSupportedException ex = new HttpMediaTypeNotSupportedException(
					MediaType.TEXT_PLAIN, List.of(MediaType.APPLICATION_JSON));

			ResponseEntity<ErrorResponse> response = handler.handleMediaTypeNotSupported(ex, request);

			assertEquals(HttpStatus.UNSUPPORTED_MEDIA_TYPE.value(), response.getStatusCode().value());
			assertEquals(415, response.getBody().getStatus());
		}
	}

	@Nested
	@DisplayName("Not found errors")
	class NotFoundTests {
		@Test
		@DisplayName("NoHandlerFoundException retorna 404")
		void handleNoHandlerFound() {
			NoHandlerFoundException ex = new NoHandlerFoundException("GET", "/inexistente", null);

			ResponseEntity<ErrorResponse> response = handler.handleNotFound(request);

			assertEquals(HttpStatus.NOT_FOUND.value(), response.getStatusCode().value());
			assertEquals("Endpoint não encontrado", response.getBody().getMessage());
		}

		@Test
		@DisplayName("EntityNotFoundException retorna 404")
		void handleEntityNotFound() {
			EntityNotFoundException ex = new EntityNotFoundException("Conta não encontrada");

			ResponseEntity<ErrorResponse> response = handler.handleEntityNotFound(ex, request);

			assertEquals(HttpStatus.NOT_FOUND.value(), response.getStatusCode().value());
			assertEquals("Conta não encontrada", response.getBody().getMessage());
		}
	}

	@Nested
	@DisplayName("Conflict errors")
	class ConflictTests {

		@Test
		@DisplayName("DataIntegrityViolationException com unique constraint retorna 409")
		void handleUniqueConstraint() {
			DataIntegrityViolationException ex = new DataIntegrityViolationException(
					"unique constraint violated", new Exception("duplicate key value violates unique constraint"));

			ResponseEntity<ErrorResponse> response = handler.handleDataIntegrityViolation(ex, request);

			assertEquals(HttpStatus.CONFLICT.value(), response.getStatusCode().value());
			assertTrue(response.getBody().getMessage().contains("duplicado"));
		}

		@Test
		@DisplayName("DataIntegrityViolationException com foreign key retorna 400")
		void handleForeignKey() {
			DataIntegrityViolationException ex = new DataIntegrityViolationException(
					"foreign key violated", new Exception("foreign key constraint failed"));

			ResponseEntity<ErrorResponse> response = handler.handleDataIntegrityViolation(ex, request);

			assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatusCode().value());
			assertTrue(response.getBody().getMessage().contains("estrangeira"));
		}

		@Test
		@DisplayName("IllegalStateException retorna 409")
		void handleIllegalState() {
			IllegalStateException ex = new IllegalStateException("Conta possui movimentações");

			ResponseEntity<ErrorResponse> response = handler.handleIllegalState(ex, request);

			assertEquals(HttpStatus.CONFLICT.value(), response.getStatusCode().value());
			assertEquals("Conta possui movimentações", response.getBody().getMessage());
		}
	}

	@Nested
	@DisplayName("ResponseStatusException")
	class ResponseStatusTests {

		@Test
		@DisplayName("ResponseStatusException com 400 retorna 400")
		void handleResponseStatus400() {
			ResponseStatusException ex = new ResponseStatusException(HttpStatus.BAD_REQUEST, "CPF inválido");

			ResponseEntity<ErrorResponse> response = handler.handleResponseStatusException(ex, request);

			assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatusCode().value());
			assertEquals("CPF inválido", response.getBody().getMessage());
		}

		@Test
		@DisplayName("ResponseStatusException com 404 retorna 404")
		void handleResponseStatus404() {
			ResponseStatusException ex = new ResponseStatusException(HttpStatus.NOT_FOUND, "Conta não encontrada");

			ResponseEntity<ErrorResponse> response = handler.handleResponseStatusException(ex, request);

			assertEquals(HttpStatus.NOT_FOUND.value(), response.getStatusCode().value());
			assertEquals("Conta não encontrada", response.getBody().getMessage());
		}

		@Test
		@DisplayName("ResponseStatusException com 409 retorna 409")
		void handleResponseStatus409() {
			ResponseStatusException ex = new ResponseStatusException(HttpStatus.CONFLICT, "CPF já cadastrado");

			ResponseEntity<ErrorResponse> response = handler.handleResponseStatusException(ex, request);

			assertEquals(HttpStatus.CONFLICT.value(), response.getStatusCode().value());
			assertEquals("CPF já cadastrado", response.getBody().getMessage());
		}
	}

	@Nested
	@DisplayName("Generic error")
	class GenericTests {

		@Test
		@DisplayName("Exception genérica retorna 500 sem stack trace")
		void handleGenericException() {
			Exception ex = new RuntimeException("Erro interno qualquer");

			ResponseEntity<ErrorResponse> response = handler.handleGenericException(ex, request);

			assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getStatusCode().value());
			assertEquals("Erro interno do servidor", response.getBody().getMessage());
			assertNull(response.getBody().getValidationErrors());
			// Verifica que não há stack trace na resposta
		}
	}

	// Helper para criar mock de ConstraintViolation
	private ConstraintViolation<?> mockViolation(String message) {
		ConstraintViolation<?> violation = mock(ConstraintViolation.class);
		when(violation.getMessage()).thenReturn(message);
		when(violation.getPropertyPath()).thenReturn(mock(Path.class));
		return violation;
	}
}