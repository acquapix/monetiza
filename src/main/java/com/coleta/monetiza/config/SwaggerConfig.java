package com.coleta.monetiza.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;

@Configuration
public class SwaggerConfig {

	@Bean
	OpenAPI getOpenAPIConfig() {
		OpenAPI openApi = new OpenAPI();
		Contact contact = new Contact()
				.name("ACP")
				.email("audrin@acquapix.com");

		License license = new License()
				.name("Apache 2.0")
				.url("https://www.apache.org/licenses/LICENSE-2.0");

		Info info = new Info()
				.title("Monetiza")
				.description("API de gestão de logística reversa de resíduos: clientes (PF/PJ), contas, movimentações financeiras e tokens.")
				.version("v1.0.0")
				.contact(contact)
				.license(license);
		return openApi.info(info);
	}
}
