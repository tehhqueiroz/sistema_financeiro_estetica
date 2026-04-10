package com.esteticash.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "formas_pagamento")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FormaPagamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @NotBlank
    private String nome;

    private boolean possuiJuros;

    @Column(precision = 5, scale = 2)
    private BigDecimal percentualJuros;

    @Column(precision = 10, scale = 2)
    private BigDecimal custoTransacao;

    @Column(updatable = false)
    private LocalDateTime criadoEm;

    @PrePersist
    void prePersist() {
        criadoEm = LocalDateTime.now();
    }
}
