package com.coleta.monetiza.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.annotation.Profile;

import com.coleta.monetiza.model.Usuario;
import com.coleta.monetiza.service.BeneficioService;
import com.coleta.monetiza.service.SubtipoResiduoService;
import com.coleta.monetiza.service.UsuarioService;

@ExtendWith(MockitoExtension.class)
@DisplayName("DevDataInitializer - usuário admin de desenvolvimento")
class DevDataInitializerTest {

	@Mock
	private UsuarioService usuarioService;

	@Mock
	private SubtipoResiduoService subtipoResiduoService;

	@Mock
	private BeneficioService beneficioService;

	@Test
	@DisplayName("Cria o usuário admin no perfil dev quando ainda não existe")
	void criaAdminQuandoNaoExiste() {
		when(usuarioService.buscarPorEmail(DevDataInitializer.ADMIN_EMAIL)).thenReturn(Optional.empty());
		when(subtipoResiduoService.findAll()).thenReturn(java.util.Collections.emptyList());
		when(beneficioService.findAll()).thenReturn(java.util.Collections.emptyList());

		new DevDataInitializer(usuarioService, subtipoResiduoService, beneficioService).run();

		verify(usuarioService).registrar(DevDataInitializer.ADMIN_NOME, DevDataInitializer.ADMIN_EMAIL,
				DevDataInitializer.ADMIN_SENHA);
		assertEquals("admin@admin.com", DevDataInitializer.ADMIN_EMAIL);
		assertEquals("admin", DevDataInitializer.ADMIN_SENHA);
	}

	@Test
	@DisplayName("Não recria o usuário admin quando ele já existe")
	void naoRecriaAdminExistente() {
		when(usuarioService.buscarPorEmail(DevDataInitializer.ADMIN_EMAIL))
				.thenReturn(Optional.of(new Usuario()));
		when(subtipoResiduoService.findAll()).thenReturn(java.util.Collections.emptyList());
		when(beneficioService.findAll()).thenReturn(java.util.Collections.emptyList());

		new DevDataInitializer(usuarioService, subtipoResiduoService, beneficioService).run();

		verify(usuarioService, never()).registrar(any(), any(), any());
	}

	@Test
	@DisplayName("Inicializador é restrito ao perfil dev")
	void inicializadorRestritoAoPerfilDev() {
		Profile profile = DevDataInitializer.class.getAnnotation(Profile.class);

		assertNotNull(profile);
		assertTrue(Arrays.asList(profile.value()).contains("dev"));
	}
}