package com.esteticash.controller;

import com.esteticash.model.*;
import com.esteticash.service.FormaPagamentoService;
import com.esteticash.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/formas-pagamento")
@RequiredArgsConstructor
public class FormaPagamentoController {

    private final FormaPagamentoService service;
    private final UsuarioService usuarioService;

    private Usuario usuario(Authentication auth) {
        return usuarioService.buscarPorEmail(auth.getName());
    }

    @GetMapping
    public List<FormaPagamento> listar(Authentication auth) {
        return service.listar(usuario(auth).getId());
    }

    @PostMapping
    public ResponseEntity<FormaPagamento> criar(@RequestBody Map<String, Object> body, Authentication auth) {
        FormaPagamento fp = FormaPagamento.builder()
                .usuario(usuario(auth))
                .nome((String) body.get("nome"))
                .possuiJuros(Boolean.TRUE.equals(body.get("possuiJuros")))
                .percentualJuros(body.get("percentualJuros") != null
                        ? new BigDecimal(body.get("percentualJuros").toString()) : null)
                .custoTransacao(body.get("custoTransacao") != null
                        ? new BigDecimal(body.get("custoTransacao").toString()) : null)
                .build();
        return ResponseEntity.ok(service.salvar(fp));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FormaPagamento> editar(@PathVariable Long id,
                                                  @RequestBody Map<String, Object> body) {
        FormaPagamento fp = service.buscarPorId(id);
        if (body.containsKey("nome")) fp.setNome((String) body.get("nome"));
        if (body.containsKey("possuiJuros")) fp.setPossuiJuros(Boolean.TRUE.equals(body.get("possuiJuros")));
        if (body.containsKey("percentualJuros") && body.get("percentualJuros") != null)
            fp.setPercentualJuros(new BigDecimal(body.get("percentualJuros").toString()));
        if (body.containsKey("custoTransacao") && body.get("custoTransacao") != null)
            fp.setCustoTransacao(new BigDecimal(body.get("custoTransacao").toString()));
        return ResponseEntity.ok(service.salvar(fp));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
