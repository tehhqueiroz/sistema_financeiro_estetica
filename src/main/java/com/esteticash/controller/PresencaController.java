package com.esteticash.controller;

import com.esteticash.dto.SessaoPendenteDTO;
import com.esteticash.model.*;
import com.esteticash.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/presencas")
@RequiredArgsConstructor
public class PresencaController {

    private final PresencaService service;
    private final UsuarioService usuarioService;
    private final ClienteService clienteService;
    private final ServicoService servicoService;
    private final EntradaService entradaService;

    private Usuario usuario(Authentication auth) {
        return usuarioService.buscarPorEmail(auth.getName());
    }

    @GetMapping
    public List<RegistroPresenca> listar(@RequestParam(required = false) String cliente,
                                          Authentication auth) {
        return service.listar(usuario(auth).getId(), cliente);
    }

    @GetMapping("/sessoes-pendentes")
    public List<SessaoPendenteDTO> sessoesPendentes(
            @RequestParam(required = false) String cliente, Authentication auth) {
        return service.sessoesPendentes(usuario(auth).getId(), cliente);
    }

    @PostMapping
    public ResponseEntity<RegistroPresenca> criar(@RequestBody Map<String, Object> body, Authentication auth) {
        RegistroPresenca p = RegistroPresenca.builder()
                .usuario(usuario(auth))
                .cliente(body.get("clienteId") != null
                        ? clienteService.buscarPorId(((Number) body.get("clienteId")).longValue()) : null)
                .servico(body.get("servicoId") != null
                        ? servicoService.buscarPorId(((Number) body.get("servicoId")).longValue()) : null)
                .entrada(body.get("entradaId") != null
                        ? entradaService.buscarPorId(((Number) body.get("entradaId")).longValue()) : null)
                .data(body.get("data") != null ? LocalDate.parse((String) body.get("data")) : null)
                .build();
        return ResponseEntity.ok(service.salvar(p));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
