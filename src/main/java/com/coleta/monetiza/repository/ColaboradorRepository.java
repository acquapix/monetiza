package com.coleta.monetiza.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.coleta.monetiza.model.Colaborador;

@Repository
public interface ColaboradorRepository extends JpaRepository<Colaborador, Long> {

	Optional<Colaborador> findByUsuario_EmailIgnoreCase(String email);

	Optional<Colaborador> findByUsuarioId(Long usuarioId);

	Optional<Colaborador> findByCpf(String cpf);

	boolean existsByCpf(String cpf);

	List<Colaborador> findByCooperativaIdOrderByUsuarioNomeAsc(Long cooperativaId);
}
