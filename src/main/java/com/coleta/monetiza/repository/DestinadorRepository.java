package com.coleta.monetiza.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.coleta.monetiza.model.Destinador;

@Repository
public interface DestinadorRepository extends JpaRepository<Destinador, Long> {

	Optional<Destinador> findByUsuario_EmailIgnoreCase(String email);

	Optional<Destinador> findByUsuarioId(Long usuarioId);

	Optional<Destinador> findByCpf(String cpf);

	boolean existsByCpf(String cpf);
}
