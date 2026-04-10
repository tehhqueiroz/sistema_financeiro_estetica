package com.esteticash.controller;

import com.esteticash.dto.*;
import com.esteticash.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.*;
import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;
    private final UsuarioService usuarioService;

    private Long uid(Authentication auth) {
        return usuarioService.buscarPorEmail(auth.getName()).getId();
    }

    @GetMapping("/resumo")
    public DashboardResumoDTO resumo(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            Authentication auth) {

        if (inicio == null) inicio = LocalDate.now().withDayOfMonth(1);
        if (fim == null)    fim    = LocalDate.now();
        return dashboardService.resumo(uid(auth), inicio, fim);
    }

    @GetMapping("/grafico")
    public List<GraficoItemDTO> grafico(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            Authentication auth) {

        if (inicio == null) inicio = LocalDate.now().minusMonths(5).withDayOfMonth(1);
        if (fim == null)    fim    = LocalDate.now();
        return dashboardService.grafico(uid(auth), inicio, fim);
    }
}
