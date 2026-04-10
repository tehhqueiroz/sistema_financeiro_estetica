package com.esteticash.controller;

import com.esteticash.model.*;
import com.esteticash.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/entradas")
@RequiredArgsConstructor
public class EntradaController {

    private final EntradaService service;
    private final UsuarioService usuarioService;
    private final ClienteService clienteService;
    private final ServicoService servicoService;
    private final FormaPagamentoService fpService;

    private Usuario usuario(Authentication auth) {
        return usuarioService.buscarPorEmail(auth.getName());
    }

    @GetMapping
    public List<RegistroEntrada> listar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            Authentication auth) {
        return service.listar(usuario(auth).getId(), inicio, fim);
    }

    @PostMapping
    public ResponseEntity<RegistroEntrada> criar(@RequestBody Map<String, Object> body, Authentication auth) {
        RegistroEntrada e = RegistroEntrada.builder()
                .usuario(usuario(auth))
                .cliente(body.get("clienteId") != null
                        ? clienteService.buscarPorId(((Number) body.get("clienteId")).longValue()) : null)
                .servico(body.get("servicoId") != null
                        ? servicoService.buscarPorId(((Number) body.get("servicoId")).longValue()) : null)
                .formaPagamento(body.get("formaPagamentoId") != null
                        ? fpService.buscarPorId(((Number) body.get("formaPagamentoId")).longValue()) : null)
                .qtdSessoes(body.get("qtdSessoes") != null
                        ? ((Number) body.get("qtdSessoes")).intValue() : null)
                .percentualDesconto(body.get("percentualDesconto") != null
                        ? new BigDecimal(body.get("percentualDesconto").toString()) : null)
                .valorTotal(body.get("valorTotal") != null
                        ? new BigDecimal(body.get("valorTotal").toString()) : null)
                .data(body.get("data") != null
                        ? LocalDate.parse((String) body.get("data")) : null)
                .notaFiscalEmitida(Boolean.TRUE.equals(body.get("notaFiscalEmitida")))
                .primeiraSessaoRealizada(Boolean.TRUE.equals(body.get("primeiraSessaoRealizada")))
                .build();
        return ResponseEntity.ok(service.salvar(e));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
