package com.coleta.monetiza.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class AbstractEntityTest {

	private static class EntidadeA extends AbstractEntity {
		private static final long serialVersionUID = 1L;

		EntidadeA(Long id) {
			setId(id);
		}
	}

	private static class EntidadeB extends AbstractEntity {
		private static final long serialVersionUID = 1L;

		EntidadeB(Long id) {
			setId(id);
		}
	}

	private static class EntidadeAProxy extends EntidadeA {
		private static final long serialVersionUID = 1L;

		EntidadeAProxy(Long id) {
			super(id);
		}
	}

	@Test
	void deveSerIgualQuandoMesmaInstancia() {
		EntidadeA entidade = new EntidadeA(1L);

		assertTrue(entidade.equals(entidade));
	}

	@Test
	void deveSerIgualQuandoMesmoId() {
		EntidadeA primeira = new EntidadeA(1L);
		EntidadeA segunda = new EntidadeA(1L);

		assertEquals(primeira, segunda);
		assertEquals(primeira.hashCode(), segunda.hashCode());
	}

	@Test
	void naoDeveSerIgualQuandoIdsDiferentes() {
		EntidadeA primeira = new EntidadeA(1L);
		EntidadeA segunda = new EntidadeA(2L);

		assertNotEquals(primeira, segunda);
	}

	@Test
	void naoDeveSerIgualANull() {
		EntidadeA entidade = new EntidadeA(1L);

		assertFalse(entidade.equals(null));
	}

	@Test
	void naoDeveSerIgualAOutroTipoComMesmoId() {
		AbstractEntity primeira = new EntidadeA(1L);
		AbstractEntity segunda = new EntidadeB(1L);

		assertNotEquals(primeira, segunda);
	}

	@Test
	void deveSerIgualASubclasseTipoProxyComMesmoId() {
		AbstractEntity entidade = new EntidadeA(1L);
		AbstractEntity proxy = new EntidadeAProxy(1L);

		assertEquals(entidade, proxy);
		assertEquals(entidade.hashCode(), proxy.hashCode());
	}
}
