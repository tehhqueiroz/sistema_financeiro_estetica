package com.esteticash.dto;

import java.math.BigDecimal;

public record DashboardResumoDTO(
    BigDecimal totalEntradas,
    BigDecimal totalSaidas,
    BigDecimal lucroTotal,
    BigDecimal nfeEmitida,
    BigDecimal nfePendente,
    BigDecimal totalPF,
    BigDecimal totalPJ,
    BigDecimal taxasCartao,
    BigDecimal retiradas
) {}
