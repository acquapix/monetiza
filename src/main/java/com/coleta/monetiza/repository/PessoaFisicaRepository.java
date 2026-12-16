package com.coleta.monetiza.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.coleta.monetiza.model.PessoaFisica;

@Repository
public interface PessoaFisicaRepository extends
				JpaRepository<PessoaFisica, Long> {

	Optional<PessoaFisica> findByCpf(String cpf);

	boolean existsByCpf(String cpf);
}
