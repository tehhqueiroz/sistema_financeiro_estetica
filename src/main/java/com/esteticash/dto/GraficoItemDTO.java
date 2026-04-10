package com.esteticash.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record GraficoItemDTO(String label, BigDecimal entradas, BigDecimal saidas) {}
