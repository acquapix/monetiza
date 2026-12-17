package com.coleta.monetiza.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.coleta.monetiza.model.AgendamentoColeta;
import com.coleta.monetiza.model.StatusColeta;

@Repository
public interface AgendamentoColetaRepository extends JpaRepository<AgendamentoColeta, Long> {

	List<AgendamentoColeta> findByDestinadorIdOrderByDataHoraDesc(Long destinadorId);

	List<AgendamentoColeta> findByCooperativaIdAndStatusOrderByDataHoraAsc(Long cooperativaId, StatusColeta status);

	List<AgendamentoColeta> findByColetadoPorIdOrderByDataConclusaoDesc(Long colaboradorId);

	boolean existsBySubtipoId(Long subtipoId);
}
