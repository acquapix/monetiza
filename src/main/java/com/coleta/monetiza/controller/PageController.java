package com.coleta.monetiza.controller;

import java.util.Calendar;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import com.coleta.monetiza.model.Conta;
import com.coleta.monetiza.model.Movimentacao;
import com.coleta.monetiza.model.PessoaFisica;
import com.coleta.monetiza.model.PessoaJuridica;
import com.coleta.monetiza.model.TipoColeta;
import com.coleta.monetiza.model.TipoMovimentacao;
import com.coleta.monetiza.service.MovimentacaoService;
import com.coleta.monetiza.service.PessoaFisicaService;
import com.coleta.monetiza.service.PessoaJuridicaService;

import jakarta.validation.Valid;

@Controller
public class PageController {

    @Autowired
    private PessoaFisicaService pessoaFisicaService;

    @Autowired
    private PessoaJuridicaService pessoaJuridicaService;

    @Autowired
    private MovimentacaoService movimentacaoService;

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/principal")
    public String principal() {
        return "principal";
    }

    @GetMapping("/feed")
    public String feed() {
        return "feed";
    }

    @GetMapping("/cadastroclientepf")
    public String cadastroCliente(Model model) {
        PessoaFisica cliente = new PessoaFisica();
        cliente.setConta(new Conta());
        model.addAttribute("cliente", cliente);
        return "cadastroclientepf";
    }

    @PostMapping("/cadastroclientepf")
    public String cadastrar(Model model, @ModelAttribute PessoaFisica cliente) {
        pessoaFisicaService.create(cliente);
        model.addAttribute("cliente", cliente);
        return "sucesso";
    }

    @GetMapping("/cadastroclientepj")
    public String cadastroPessoaJuridica(Model model) {
        PessoaJuridica cliente = new PessoaJuridica();
        cliente.setConta(new Conta());
        model.addAttribute("cliente", cliente);
        return "cadastroclientepj";
    }

    @PostMapping("/cadastroclientepj")
    public String cadastrar(Model model, @ModelAttribute PessoaJuridica cliente) {
        pessoaJuridicaService.create(cliente);
        model.addAttribute("cliente", cliente);
        return "sucessopj";
    }

    @GetMapping("/cadastrocolabora")
    public String cadastroColabora(Model model) {
        model.addAttribute("colaboradores", pessoaJuridicaService.findAll());
        return "cadastrocolabora";
    }

    @GetMapping("/perfil")
    public String perfilUsuario() {
        return "perfilusuario";
    }

    @GetMapping("/buscar")
    public String buscarPorRamoAtividade(@RequestParam("ramoAtividade") String ramoAtividade, Model model) {
        if (ramoAtividade == null || ramoAtividade.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O ramo de atividade é obrigatório");
        }

        // Busca as pessoas jurídicas pelo ramo de atividade
        List<PessoaJuridica> resultados = pessoaJuridicaService.buscarPorRamoAtividade(ramoAtividade.trim())
                .stream()
                .filter(cooperativa -> cooperativa != null && cooperativa.getConta() != null)
                .toList();
        model.addAttribute("resultados", resultados);
        return "resultados"; // Nome do template HTML para exibir os resultados
    }

    @GetMapping("/cadastrarcoleta")
    public String cadastroColeta(Model model, @RequestParam Long cooperativaId,
            @RequestParam(required = false) TipoColeta tipoColeta) {
        PessoaJuridica cooperativa = buscarCooperativaComConta(cooperativaId);
        Movimentacao movimentacao = new Movimentacao();
        movimentacao.setTipo(TipoMovimentacao.ENTRADA);
        movimentacao.setTipoColeta(tipoColeta != null ? tipoColeta : TipoColeta.SECO);
        model.addAttribute("cooperativa", cooperativa);
        model.addAttribute("movimentacao", movimentacao);
        return "cadastrarcoleta";
    }

    @PostMapping("/cadastrarcoleta")
    public String cadastrar(@Valid @ModelAttribute Movimentacao movimentacao, BindingResult bindingResult,
            @RequestParam Long cooperativaId) {
        if (bindingResult.hasErrors()) {
            String mensagem = bindingResult.getAllErrors().stream()
                    .map(erro -> erro.getDefaultMessage() != null ? erro.getDefaultMessage() : "Dados inválidos")
                    .sorted()
                    .collect(Collectors.joining("; "));
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
        }

        PessoaJuridica cooperativa = buscarCooperativaComConta(cooperativaId);
        movimentacao.setTipo(TipoMovimentacao.ENTRADA);
        movimentacao.setConta(cooperativa.getConta());
        movimentacao.setData(Calendar.getInstance());
        movimentacaoService.registrar(movimentacao)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Conta da cooperativa não encontrada"));
        return "redirect:/feed";
    }

    private PessoaJuridica buscarCooperativaComConta(Long cooperativaId) {
        if (cooperativaId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "cooperativaId é obrigatório");
        }
        return pessoaJuridicaService.findById(cooperativaId)
                .filter(cooperativa -> cooperativa.getConta() != null && cooperativa.getConta().getId() != null)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Cooperativa não encontrada ou sem conta"));
    }
}
