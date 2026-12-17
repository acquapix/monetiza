package com.coleta.monetiza.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.coleta.monetiza.model.Cooperado;

@Repository
public interface CooperadoRepository extends JpaRepository<Cooperado, Long> {

	Optional<Cooperado> findByUsuario_EmailIgnoreCase(String email);

	Optional<Cooperado> findByUsuarioId(Long usuarioId);

	Optional<Cooperado> findByCooperativaId(Long cooperativaId);
}
