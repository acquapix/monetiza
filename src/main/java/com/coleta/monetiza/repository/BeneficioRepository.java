package com.coleta.monetiza.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.coleta.monetiza.model.Beneficio;

@Repository
public interface BeneficioRepository extends JpaRepository<Beneficio, Long> {

	List<Beneficio> findByAtivoTrueOrderByCustoTokensAsc();

	boolean existsByNomeIgnoreCase(String nome);

	java.util.Optional<Beneficio> findByNomeIgnoreCase(String nome);
}
