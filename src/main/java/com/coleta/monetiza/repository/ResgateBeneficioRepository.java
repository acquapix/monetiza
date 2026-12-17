package com.coleta.monetiza.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.coleta.monetiza.model.ResgateBeneficio;

@Repository
public interface ResgateBeneficioRepository extends JpaRepository<ResgateBeneficio, Long> {

	List<ResgateBeneficio> findByDestinadorIdOrderByDataDesc(Long destinadorId);
}
