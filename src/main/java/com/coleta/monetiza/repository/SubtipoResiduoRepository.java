package com.coleta.monetiza.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.coleta.monetiza.model.SubtipoResiduo;
import com.coleta.monetiza.model.TipoColeta;

@Repository
public interface SubtipoResiduoRepository extends JpaRepository<SubtipoResiduo, Long> {

	List<SubtipoResiduo> findByCriadoPorIsNullAndAtivoTrueOrderByCategoriaAscNomeAsc();

	@Query("""
			select s from SubtipoResiduo s
			where s.ativo = true and (s.criadoPor is null or s.criadoPor.id = :destinadorId)
			order by s.categoria, s.nome
			""")
	List<SubtipoResiduo> findDisponiveisParaDestinador(@Param("destinadorId") Long destinadorId);

	boolean existsByNomeIgnoreCaseAndCategoriaAndCriadoPorIsNull(String nome, TipoColeta categoria);

	boolean existsByNomeIgnoreCaseAndCategoriaAndCriadoPorId(String nome, TipoColeta categoria, Long destinadorId);

	java.util.Optional<SubtipoResiduo> findByNomeIgnoreCaseAndCategoriaAndCriadoPorIsNull(String nome,
			TipoColeta categoria);
}
