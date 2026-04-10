package com.esteticash.controller;

import com.esteticash.model.*;
import com.esteticash.service.ServicoService;
import com.esteticash.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/servicos")
@RequiredArgsConstructor
public class ServicoController {

    private final ServicoService service;
    private final UsuarioService usuarioService;

    private Usuario usuario(Authentication auth) {
        return usuarioService.buscarPorEmail(auth.getName());
    }

    @GetMapping
    public List<Servico> listar(@RequestParam(required = false) String q, Authentication auth) {
        return service.buscar(usuario(auth).getId(), q);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Servico> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<Servico> criar(@RequestBody Map<String, Object> body, Authentication auth) {
        Servico s = Servico.builder()
                .usuario(usuario(auth))
                .nome((String) body.get("nome"))
                .valor(body.get("valor") != null
                        ? new BigDecimal(body.get("valor").toString()) : null)
                .tempoMinutos(body.get("tempoMinutos") != null
                        ? ((Number) body.get("tempoMinutos")).intValue() : null)
                .build();

        // descontos
        if (body.get("descontos") instanceof List<?> lista) {
            for (Object item : lista) {
                if (item instanceof Map<?,?> m) {
                    DescontoServico d = DescontoServico.builder()
                            .servico(s)
                            .qtdSessoes(m.get("qtdSessoes") != null
                                    ? ((Number) m.get("qtdSessoes")).intValue() : null)
                            .percentualDesconto(m.get("percentualDesconto") != null
                                    ? new BigDecimal(m.get("percentualDesconto").toString()) : null)
                            .build();
                    s.getDescontos().add(d);
                }
            }
        }
        return ResponseEntity.ok(service.salvar(s));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Servico> editar(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Servico s = service.buscarPorId(id);
        if (body.containsKey("nome")) s.setNome((String) body.get("nome"));
        if (body.containsKey("valor") && body.get("valor") != null)
            s.setValor(new BigDecimal(body.get("valor").toString()));
        if (body.containsKey("tempoMinutos") && body.get("tempoMinutos") != null)
            s.setTempoMinutos(((Number) body.get("tempoMinutos")).intValue());
        return ResponseEntity.ok(service.salvar(s));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
