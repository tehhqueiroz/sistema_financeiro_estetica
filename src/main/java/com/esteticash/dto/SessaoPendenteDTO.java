package com.esteticash.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SessaoPendenteDTO(
    Long entradaId,
    LocalDate dataCompra,
    String nomeServico,
    String nomeCliente,
    int sessoesPagas,
    int sessoesUtilizadas,
    int sessoesPendentes
) {}
