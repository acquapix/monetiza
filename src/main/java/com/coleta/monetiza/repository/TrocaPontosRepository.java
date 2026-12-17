package com.coleta.monetiza.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.coleta.monetiza.model.TrocaPontos;

@Repository
public interface TrocaPontosRepository extends JpaRepository<TrocaPontos, Long> {

	List<TrocaPontos> findByDestinadorIdOrderByDataDesc(Long destinadorId);
}
