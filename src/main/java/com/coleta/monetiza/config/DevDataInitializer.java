package com.coleta.monetiza.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.coleta.monetiza.model.TipoColeta;
import com.coleta.monetiza.service.BeneficioService;
import com.coleta.monetiza.service.SubtipoResiduoService;
import com.coleta.monetiza.service.UsuarioService;

@Component
@Profile("dev")
public class DevDataInitializer implements CommandLineRunner {

	public static final String ADMIN_NOME = "Admin";
	public static final String ADMIN_EMAIL = "admin@admin.com";
	public static final String ADMIN_SENHA = "admin";

	private final UsuarioService usuarioService;
	private final SubtipoResiduoService subtipoResiduoService;
	private final BeneficioService beneficioService;

	public DevDataInitializer(UsuarioService usuarioService, SubtipoResiduoService subtipoResiduoService,
			BeneficioService beneficioService) {
		this.usuarioService = usuarioService;
		this.subtipoResiduoService = subtipoResiduoService;
		this.beneficioService = beneficioService;
	}

	@Override
	public void run(String... args) {
		if (usuarioService.buscarPorEmail(ADMIN_EMAIL).isEmpty()) {
			usuarioService.registrar(ADMIN_NOME, ADMIN_EMAIL, ADMIN_SENHA);
		}
		semearSubtipos();
		semearBeneficios();
	}

	private void semearSubtipos() {
		if (!subtipoResiduoService.findAll().isEmpty()) {
			return;
		}
		criarSubtipo("Papel", TipoColeta.SECO);
		criarSubtipo("Papelão", TipoColeta.SECO);
		criarSubtipo("Plástico", TipoColeta.SECO);
		criarSubtipo("Vidro", TipoColeta.SECO);
		criarSubtipo("Metal", TipoColeta.SECO);
		criarSubtipo("Alumínio", TipoColeta.SECO);
		criarSubtipo("Restos de alimentos", TipoColeta.UMIDO);
		criarSubtipo("Cascas de frutas", TipoColeta.UMIDO);
		criarSubtipo("Borra de café", TipoColeta.UMIDO);
		criarSubtipo("Compostagem", TipoColeta.UMIDO);
		criarSubtipo("Celular", TipoColeta.ELETROELETRONICO);
		criarSubtipo("Computador", TipoColeta.ELETROELETRONICO);
		criarSubtipo("Pilhas e baterias", TipoColeta.ELETROELETRONICO);
		criarSubtipo("Cabos e carregadores", TipoColeta.ELETROELETRONICO);
		criarSubtipo("Eletrodomésticos", TipoColeta.ELETROELETRONICO);
	}

	private void criarSubtipo(String nome, TipoColeta categoria) {
		subtipoResiduoService.criarPadrao(nome, categoria);
	}

	private void semearBeneficios() {
		if (!beneficioService.findAll().isEmpty()) {
			return;
		}
		beneficioService.criarPadrao("Desconto de 10% em compras",
				"Desconto em compras de estabelecimentos conveniados.", 5);
		beneficioService.criarPadrao("Desconto de 20% em compras",
				"Desconto em compras de estabelecimentos conveniados.", 10);
		beneficioService.criarPadrao("Frete grátis em pedidos",
				"Frete grátis em pedidos de parceiros conveniados.", 8);
		beneficioService.criarPadrao("Voucher de R$ 25",
				"Voucher para uso em estabelecimentos conveniados.", 15);
	}
}
