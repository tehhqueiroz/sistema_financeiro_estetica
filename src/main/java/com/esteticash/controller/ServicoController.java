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

    private Integer toInt(Object val) {
        if (val == null) return null;
        if (val instanceof Number) return ((Number) val).intValue();
        try { return Integer.parseInt(val.toString().trim()); }
        catch (NumberFormatException e) { return null; }
    }

    private BigDecimal toBD(Object val) {
        if (val == null) return null;
        String s = val.toString().trim().replace(",", ".");
        if (s.isEmpty()) return null;
        try { return new BigDecimal(s); }
        catch (NumberFormatException e) { return null; }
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
                .valor(toBD(body.get("valor")))
                .tempoMinutos(toInt(body.get("tempoMinutos")))
                .build();

        if (body.get("descontos") instanceof List<?> lista) {
            for (Object item : lista) {
                if (item instanceof Map<?,?> m) {
                    DescontoServico d = DescontoServico.builder()
                            .servico(s)
                            .qtdSessoes(toInt(m.get("qtdSessoes")))
                            .percentualDesconto(toBD(m.get("percentualDesconto")))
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
        if (body.containsKey("nome"))         s.setNome((String) body.get("nome"));
        if (body.containsKey("valor"))        s.setValor(toBD(body.get("valor")));
        if (body.containsKey("tempoMinutos")) s.setTempoMinutos(toInt(body.get("tempoMinutos")));
        return ResponseEntity.ok(service.salvar(s));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
