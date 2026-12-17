package com.coleta.monetiza.controller;

import java.util.Calendar;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import com.coleta.monetiza.model.Cliente;
import com.coleta.monetiza.model.Conta;
import com.coleta.monetiza.model.Movimentacao;
import com.coleta.monetiza.model.PerfilUsuario;
import com.coleta.monetiza.model.PessoaFisica;
import com.coleta.monetiza.model.PessoaJuridica;
import com.coleta.monetiza.model.TipoColeta;
import com.coleta.monetiza.model.TipoMovimentacao;
import com.coleta.monetiza.model.Usuario;
import com.coleta.monetiza.security.SessaoUsuario;
import com.coleta.monetiza.service.DestinadorService;
import com.coleta.monetiza.service.MovimentacaoService;
import com.coleta.monetiza.service.PessoaFisicaService;
import com.coleta.monetiza.service.PessoaJuridicaService;
import com.coleta.monetiza.service.UsuarioService;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Controller
public class PageController {

    @Autowired
    private PessoaFisicaService pessoaFisicaService;

    @Autowired
    private PessoaJuridicaService pessoaJuridicaService;

    @Autowired
    private MovimentacaoService movimentacaoService;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private DestinadorService destinadorService;

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/principal")
    public String principal(HttpSession session, Model model) {
        Usuario usuario = usuarioAtual(session);
        model.addAttribute("usuario", usuario);
        if (usuario != null) {
            PerfilUsuario perfil = perfilDe(usuario);
            model.addAttribute("perfilNome", perfil.name());
            model.addAttribute("perfilDescricao", perfil.getDescricao());
            if (perfil == PerfilUsuario.DESTINADOR) {
                destinadorService.buscarPorUsuarioEmail(usuario.getEmail())
                        .ifPresent(destinador -> model.addAttribute("destinador", destinador));
            }
        }
        return "principal";
    }

    @GetMapping("/feed")
    public String feed(HttpSession session, Model model) {
        model.addAttribute("usuario", usuarioAtual(session));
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
    public String cadastrar(Model model, @ModelAttribute PessoaFisica cliente, HttpServletResponse response) {
        try {
            pessoaFisicaService.create(cliente);
            model.addAttribute("cliente", cliente);
            return "sucesso";
        } catch (ResponseStatusException ex) {
            return exibirErroCadastro(model, cliente, "cadastroclientepf", ex.getReason(),
                    ex.getStatusCode().value(), response);
        } catch (DataIntegrityViolationException ex) {
            return exibirErroCadastro(model, cliente, "cadastroclientepf", "CPF já cadastrado",
                    HttpStatus.CONFLICT.value(), response);
        }
    }

    @GetMapping("/cadastroclientepj")
    public String cadastroPessoaJuridica(Model model) {
        PessoaJuridica cliente = new PessoaJuridica();
        cliente.setConta(new Conta());
        model.addAttribute("cliente", cliente);
        return "cadastroclientepj";
    }

    @PostMapping("/cadastroclientepj")
    public String cadastrar(Model model, @ModelAttribute PessoaJuridica cliente, HttpServletResponse response) {
        try {
            pessoaJuridicaService.create(cliente);
            model.addAttribute("cliente", cliente);
            return "sucessopj";
        } catch (ResponseStatusException ex) {
            return exibirErroCadastro(model, cliente, "cadastroclientepj", ex.getReason(),
                    ex.getStatusCode().value(), response);
        } catch (DataIntegrityViolationException ex) {
            return exibirErroCadastro(model, cliente, "cadastroclientepj", "CNPJ já cadastrado",
                    HttpStatus.CONFLICT.value(), response);
        }
    }

    @GetMapping("/cadastrocolabora")
    public String cadastroColabora(Model model) {
        model.addAttribute("colaboradores", pessoaJuridicaService.findAll());
        return "cadastrocolabora";
    }

    @GetMapping("/perfil")
    public String perfilUsuario(HttpSession session, Model model) {
        return SessaoUsuario.email(session)
                .flatMap(usuarioService::buscarPorEmail)
                .map(usuario -> {
                    PerfilUsuario perfil = perfilDe(usuario);
                    model.addAttribute("usuario", usuario);
                    model.addAttribute("perfilNome", perfil.name());
                    model.addAttribute("perfilDescricao", perfil.getDescricao());
                    if (perfil == PerfilUsuario.DESTINADOR) {
                        destinadorService.buscarPorUsuarioEmail(usuario.getEmail())
                                .ifPresent(destinador -> model.addAttribute("destinador", destinador));
                    }
                    return "perfilusuario";
                })
                .orElse("redirect:/");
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
    public String cadastrar(@ModelAttribute Movimentacao movimentacao, BindingResult bindingResult,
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

    private Usuario usuarioAtual(HttpSession session) {
        return SessaoUsuario.email(session).flatMap(usuarioService::buscarPorEmail).orElse(null);
    }

    private PerfilUsuario perfilDe(Usuario usuario) {
        return usuario != null && usuario.getPerfil() != null ? usuario.getPerfil() : PerfilUsuario.ADMIN;
    }

    private String exibirErroCadastro(Model model, Cliente cliente, String view, String mensagem,
            int status, HttpServletResponse response) {
        String mensagemErro = (mensagem == null || mensagem.isBlank())
                ? "Não foi possível realizar o cadastro"
                : mensagem;
        response.setStatus(status);
        model.addAttribute("cliente", cliente);
        model.addAttribute("erro", mensagemErro);
        return view;
    }
}
