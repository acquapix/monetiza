package com.coleta.monetiza.service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class DocumentoValidatorTest {

	@Nested
	@DisplayName("CPF validation")
	class CpfTests {

		@Test
		@DisplayName("Valid CPF without formatting")
		void validCpfWithoutFormatting() {
			String cpf = "52998224725";
			assertEquals(cpf, DocumentoValidator.normalizarCpf(cpf));
		}

		@Test
		@DisplayName("Valid CPF with formatting")
		void validCpfWithFormatting() {
			String cpf = "529.982.247-25";
			assertEquals("52998224725", DocumentoValidator.normalizarCpf(cpf));
		}

		@ParameterizedTest
		@ValueSource(strings = { "11111111111", "22222222222", "00000000000" })
		@DisplayName("Reject CPF with all same digits")
		void rejectAllSameDigits(String cpf) {
			assertNull(DocumentoValidator.normalizarCpf(cpf));
		}

		@Test
		@DisplayName("Reject CPF with invalid first check digit")
		void rejectInvalidFirstDigit() {
			assertNull(DocumentoValidator.normalizarCpf("52998224735"));
		}

		@Test
		@DisplayName("Reject CPF with invalid second check digit")
		void rejectInvalidSecondDigit() {
			assertNull(DocumentoValidator.normalizarCpf("52998224726"));
		}

		@ParameterizedTest
		@ValueSource(strings = { "123", "abc", "123.456.789-1", "" })
		@DisplayName("Reject malformed CPF")
		void rejectMalformed(String cpf) {
			assertNull(DocumentoValidator.normalizarCpf(cpf));
		}

		@Test
		@DisplayName("Handle null CPF")
		void handleNull() {
			assertNull(DocumentoValidator.normalizarCpf(null));
		}
	}

	@Nested
	@DisplayName("CNPJ validation")
	class CnpjTests {

		@Test
		@DisplayName("Valid CNPJ without formatting")
		void validCnpjWithoutFormatting() {
			String cnpj = "11222333000181";
			assertEquals(cnpj, DocumentoValidator.normalizarCnpj(cnpj));
		}

		@Test
		@DisplayName("Valid CNPJ with formatting")
		void validCnpjWithFormatting() {
			String cnpj = "11.222.333/0001-81";
			assertEquals("11222333000181", DocumentoValidator.normalizarCnpj(cnpj));
		}

		@ParameterizedTest
		@ValueSource(strings = { "11111111111111", "22222222222222", "00000000000000" })
		@DisplayName("Reject CNPJ with all same digits")
		void rejectAllSameDigits(String cnpj) {
			assertNull(DocumentoValidator.normalizarCnpj(cnpj));
		}

		@Test
		@DisplayName("Reject CNPJ with invalid first check digit")
		void rejectInvalidFirstDigit() {
			assertNull(DocumentoValidator.normalizarCnpj("11222333000182"));
		}

		@Test
		@DisplayName("Reject CNPJ with invalid second check digit")
		void rejectInvalidSecondDigit() {
			assertNull(DocumentoValidator.normalizarCnpj("11222333000180"));
		}

		@ParameterizedTest
		@ValueSource(strings = { "123", "abc", "12.345.678/0001-1", "" })
		@DisplayName("Reject malformed CNPJ")
		void rejectMalformed(String cnpj) {
			assertNull(DocumentoValidator.normalizarCnpj(cnpj));
		}

		@Test
		@DisplayName("Handle null CNPJ")
		void handleNull() {
			assertNull(DocumentoValidator.normalizarCnpj(null));
		}
	}
}