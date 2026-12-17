package com.coleta.monetiza.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.coleta.monetiza.dto.AgendamentoColetaRequest;
import com.coleta.monetiza.model.AgendamentoColeta;
import com.coleta.monetiza.model.Colaborador;
import com.coleta.monetiza.model.Destinador;
import com.coleta.monetiza.model.LocalColeta;
import com.coleta.monetiza.model.PessoaJuridica;
import com.coleta.monetiza.model.StatusColeta;
import com.coleta.monetiza.model.SubtipoResiduo;
import com.coleta.monetiza.repository.AgendamentoColetaRepository;

@Service
public class AgendamentoColetaService extends AbstractService<AgendamentoColeta> {

	private final AgendamentoColetaRepository repository;
	private final DestinadorService destinadorService;
	private final PessoaJuridicaService pessoaJuridicaService;
	private final SubtipoResiduoService subtipoResiduoService;
	private final ValidacaoService validacaoService;

	public AgendamentoColetaService(AgendamentoColetaRepository repository, DestinadorService destinadorService,
			PessoaJuridicaService pessoaJuridicaService, SubtipoResiduoService subtipoResiduoService,
			ValidacaoService validacaoService) {
		super(repository);
		this.repository = repository;
		this.destinadorService = destinadorService;
		this.pessoaJuridicaService = pessoaJuridicaService;
		this.subtipoResiduoService = subtipoResiduoService;
		this.validacaoService = validacaoService;
	}

	@Transactional
	public AgendamentoColeta agendar(Destinador destinador, AgendamentoColetaRequest request) {
		if (destinador == null || destinador.getId() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Destinador inválido");
		}
		validacaoService.validar(request);

		LocalDateTime dataHora = lerDataHora(request.getDataHora());
		if (dataHora.isBefore(LocalDateTime.now())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"A data e hora da coleta deve ser posterior ao momento atual");
		}

		SubtipoResiduo subtipo = subtipoResiduoService.findById(request.getSubtipoId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Subtipo não encontrado"));
		if (subtipo.getCategoria() != request.getCategoria()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"O subtipo selecionado não pertence à categoria informada");
		}
		if (subtipo.getCriadoPor() != null && !subtipo.getCriadoPor().getId().equals(destinador.getId())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Subtipo não disponível para este destinador");
		}

		PessoaJuridica cooperativa = pessoaJuridicaService.findById(request.getCooperativaId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
						"Cooperativa não encontrada"));

		String enderecoEntrega = request.getEnderecoEntrega() == null ? null : request.getEnderecoEntrega().trim();
		if (request.getLocal() == LocalColeta.PONTO_ENTREGA && (enderecoEntrega == null || enderecoEntrega.isBlank())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Informe o endereço do ponto de entrega no beneficiário");
		}

		AgendamentoColeta agendamento = new AgendamentoColeta();
		agendamento.setDestinador(destinador);
		agendamento.setCategoria(request.getCategoria());
		agendamento.setSubtipo(subtipo);
		agendamento.setDataHora(dataHora);
		agendamento.setLocal(request.getLocal());
		agendamento.setEnderecoEntrega(request.getLocal() == LocalColeta.PONTO_ENTREGA ? enderecoEntrega : null);
		agendamento.setCooperativa(cooperativa);
		agendamento.setStatus(StatusColeta.AGENDADA);
		return repository.save(agendamento);
	}

	@Transactional
	public AgendamentoColeta concluir(Long agendamentoId, BigDecimal pesoKg, Colaborador colaborador) {
		if (colaborador == null || colaborador.getId() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Colaborador inválido");
		}
		if (pesoKg == null || pesoKg.signum() <= 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O peso coletado deve ser maior que zero");
		}

		AgendamentoColeta agendamento = repository.findById(agendamentoId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agendamento não encontrado"));
		if (agendamento.getStatus() != StatusColeta.AGENDADA) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Este agendamento não está mais pendente");
		}
		if (!agendamento.getCooperativa().getId().equals(colaborador.getCooperativa().getId())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN,
					"Este agendamento pertence a outra cooperativa");
		}

		agendamento.setStatus(StatusColeta.CONCLUIDA);
		agendamento.setPesoKg(pesoKg);
		agendamento.setPontosGerados(pesoKg);
		agendamento.setColetadoPor(colaborador);
		agendamento.setDataConclusao(LocalDateTime.now());
		destinadorService.adicionarPontos(agendamento.getDestinador(), pesoKg);
		return repository.save(agendamento);
	}

	public List<AgendamentoColeta> listarPorDestinador(Long destinadorId) {
		return repository.findByDestinadorIdOrderByDataHoraDesc(destinadorId);
	}

	public List<AgendamentoColeta> listarPendentesPorCooperativa(Long cooperativaId) {
		return repository.findByCooperativaIdAndStatusOrderByDataHoraAsc(cooperativaId, StatusColeta.AGENDADA);
	}

	public List<AgendamentoColeta> listarConcluidasPorColaborador(Long colaboradorId) {
		return repository.findByColetadoPorIdOrderByDataConclusaoDesc(colaboradorId);
	}

	private LocalDateTime lerDataHora(String dataHora) {
		if (dataHora == null || dataHora.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A data e hora são obrigatórias");
		}
		try {
			return LocalDateTime.parse(dataHora.trim());
		} catch (DateTimeParseException ex) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Data e hora inválidas");
		}
	}
}
