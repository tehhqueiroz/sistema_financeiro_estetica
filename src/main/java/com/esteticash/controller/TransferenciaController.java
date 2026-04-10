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
@RequestMapping("/api/transferencias")
@RequiredArgsConstructor
public class TransferenciaController {

    private final TransferenciaService service;
    private final UsuarioService usuarioService;

    private Usuario usuario(Authentication auth) {
        return usuarioService.buscarPorEmail(auth.getName());
    }

    @GetMapping
    public List<RegistroTransferencia> listar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            Authentication auth) {
        return service.listar(usuario(auth).getId(), inicio, fim);
    }

    @PostMapping
    public ResponseEntity<RegistroTransferencia> criar(@RequestBody Map<String, Object> body, Authentication auth) {
        RegistroTransferencia t = RegistroTransferencia.builder()
                .usuario(usuario(auth))
                .data(body.get("data") != null ? LocalDate.parse((String) body.get("data")) : null)
                .valor(body.get("valor") != null
                        ? new BigDecimal(body.get("valor").toString()) : null)
                .observacao((String) body.get("observacao"))
                .build();
        return ResponseEntity.ok(service.salvar(t));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
