package com.coleta.monetiza.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.coleta.monetiza.model.Destinador;
import com.coleta.monetiza.model.SubtipoResiduo;
import com.coleta.monetiza.model.TipoColeta;
import com.coleta.monetiza.repository.SubtipoResiduoRepository;

@Service
public class SubtipoResiduoService extends AbstractService<SubtipoResiduo> {

	private final SubtipoResiduoRepository repository;

	public SubtipoResiduoService(SubtipoResiduoRepository repository) {
		super(repository);
		this.repository = repository;
	}

	public List<SubtipoResiduo> listarDisponiveis(Destinador destinador) {
		if (destinador == null || destinador.getId() == null) {
			return repository.findByCriadoPorIsNullAndAtivoTrueOrderByCategoriaAscNomeAsc();
		}
		return repository.findDisponiveisParaDestinador(destinador.getId());
	}

	@Transactional
	public SubtipoResiduo criar(String nome, TipoColeta categoria, Destinador destinador) {
		if (destinador == null || destinador.getId() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Destinador inválido");
		}
		if (nome == null || nome.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O nome do subtipo é obrigatório");
		}
		if (categoria == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A categoria do resíduo é obrigatória");
		}

		String nomeNormalizado = nome.trim();
		if (nomeNormalizado.length() > 60) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"O nome do subtipo deve ter no máximo 60 caracteres");
		}
		if (repository.existsByNomeIgnoreCaseAndCategoriaAndCriadoPorId(nomeNormalizado, categoria,
				destinador.getId())
				|| repository.existsByNomeIgnoreCaseAndCategoriaAndCriadoPorIsNull(nomeNormalizado, categoria)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Subtipo já cadastrado para esta categoria");
		}

		SubtipoResiduo subtipo = new SubtipoResiduo();
		subtipo.setNome(nomeNormalizado);
		subtipo.setCategoria(categoria);
		subtipo.setPersonalizado(true);
		subtipo.setAtivo(true);
		subtipo.setCriadoPor(destinador);
		return repository.save(subtipo);
	}

	@Transactional
	public SubtipoResiduo criarPadrao(String nome, TipoColeta categoria) {
		return repository.findByNomeIgnoreCaseAndCategoriaAndCriadoPorIsNull(nome, categoria)
				.orElseGet(() -> {
					SubtipoResiduo subtipo = new SubtipoResiduo();
					subtipo.setNome(nome);
					subtipo.setCategoria(categoria);
					subtipo.setPersonalizado(false);
					subtipo.setAtivo(true);
					return repository.save(subtipo);
				});
	}
}
